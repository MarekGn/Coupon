package pl.empik.coupons.ipgeo.error;

import org.springframework.http.HttpStatus;
import pl.empik.coupons.shared.error.ApiException;

public class GeoLocationUnavailableException extends ApiException {

    public GeoLocationUnavailableException(String detail) {
        super(HttpStatus.BAD_GATEWAY, "geo-location-unavailable", "Geo-location unavailable", detail);
    }
}
