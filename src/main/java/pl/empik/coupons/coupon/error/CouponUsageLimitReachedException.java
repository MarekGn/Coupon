package pl.empik.coupons.coupon.error;

import org.springframework.http.HttpStatus;
import pl.empik.coupons.shared.error.ApiException;

public class CouponUsageLimitReachedException extends ApiException {

    public CouponUsageLimitReachedException(String code) {
        super(HttpStatus.CONFLICT, "coupon-usage-limit-reached", "Coupon usage limit reached",
                "Coupon " + code + " has reached maximum usage limit");
    }
}
