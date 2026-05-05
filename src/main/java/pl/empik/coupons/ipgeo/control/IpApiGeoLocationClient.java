package pl.empik.coupons.ipgeo.control;


import java.time.Duration;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import pl.empik.coupons.ipgeo.config.GeoLocationProperties;
import pl.empik.coupons.ipgeo.error.GeoLocationUnavailableException;

@Service
class IpApiGeoLocationClient {

    private static final Logger log = LoggerFactory.getLogger(IpApiGeoLocationClient.class);

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(2);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration CACHE_TTL = Duration.ofMinutes(10);
    private static final long CACHE_MAX_SIZE = 10_000L;
    private static final String SUCCESS_STATUS = "success";

    private final RestClient restClient;
    private final Cache<String, IpApiResponse> cache;

    IpApiGeoLocationClient(RestClient.Builder restClientBuilder, GeoLocationProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout((int) CONNECT_TIMEOUT.toMillis());
        requestFactory.setReadTimeout((int) READ_TIMEOUT.toMillis());
        this.restClient = restClientBuilder
                .baseUrl(properties.baseUrl())
                .requestFactory(requestFactory)
                .build();
        this.cache = Caffeine.newBuilder()
                .expireAfterWrite(CACHE_TTL)
                .maximumSize(CACHE_MAX_SIZE)
                .build();
    }

    public IpApiResponse resolveIp(String ipAddress) {
        return cache.get(ipAddress, this::callApi);
    }

    private IpApiResponse callApi(String ipAddress) {
        try {
            IpApiResponse response = restClient.get()
                    .uri("/{ipAddress}?fields=status,countryCode,message", ipAddress)
                    .retrieve()
                    .body(IpApiResponse.class);
            if (response == null || !SUCCESS_STATUS.equals(response.status())) {
                String upstreamMessage = response != null && response.message() != null
                        ? ": " + response.message()
                        : "";
                log.error("ip-api returned non-success for IP {}. Msg {}", ipAddress, upstreamMessage);
                throw new GeoLocationUnavailableException(
                        "ip-api returned non-success for IP " + ipAddress);
            }
            return response;
        } catch (RestClientException exception) {
            throw new GeoLocationUnavailableException("Could not resolve country for IP address");
        }
    }
}
