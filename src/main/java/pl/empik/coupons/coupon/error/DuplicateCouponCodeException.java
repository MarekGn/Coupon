package pl.empik.coupons.coupon.error;

import org.springframework.http.HttpStatus;
import pl.empik.coupons.shared.error.ApiException;

public class DuplicateCouponCodeException extends ApiException {

    public DuplicateCouponCodeException(String code) {
        super(HttpStatus.CONFLICT, "coupon-code-already-exists", "Coupon code already exists",
                "Coupon code " + code + " already exists");
    }
}
