package pl.empik.coupons.ipgeo.control;

import org.springframework.stereotype.Service;

@Service
public class IpGeoService {

    private final IpApiGeoLocationClient ipApiGeoLocationClient;

    public IpGeoService(IpApiGeoLocationClient ipApiGeoLocationClient) {
        this.ipApiGeoLocationClient = ipApiGeoLocationClient;
    }

    public String resolve(String ipAddress) {
        String trimmed = ipAddress.trim();
        return ipApiGeoLocationClient.resolveIp(trimmed).countryCode();
    }
}
