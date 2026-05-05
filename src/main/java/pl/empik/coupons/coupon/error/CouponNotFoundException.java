package pl.empik.coupons.coupon.error;

import org.springframework.http.HttpStatus;
import pl.empik.coupons.shared.error.ApiException;

public class CouponNotFoundException extends ApiException {

    public CouponNotFoundException(String code) {
        super(HttpStatus.NOT_FOUND, "coupon-not-found", "Coupon not found",
                "Coupon code " + code + " does not exist");
    }
}
