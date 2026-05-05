package pl.empik.coupons.ipgeo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ipgeo.ip-api")
public record GeoLocationProperties(String baseUrl) {
}
