package pl.empik.coupons.coupon.error;

import org.springframework.http.HttpStatus;
import pl.empik.coupons.shared.error.ApiException;

public class CountryNotAllowedException extends ApiException {

    public CountryNotAllowedException(String code, String expectedCountry, String actualCountry) {
        super(HttpStatus.FORBIDDEN, "coupon-country-not-allowed", "Coupon not allowed in this country",
                "Coupon " + code + " is allowed only for " + expectedCountry + ", but request came from " + actualCountry);
    }
}
