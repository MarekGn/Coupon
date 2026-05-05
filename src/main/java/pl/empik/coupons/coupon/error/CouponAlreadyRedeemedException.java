package pl.empik.coupons.coupon.error;

import org.springframework.http.HttpStatus;
import pl.empik.coupons.shared.error.ApiException;

import java.util.UUID;

public class CouponAlreadyRedeemedException extends ApiException {

    public CouponAlreadyRedeemedException(String code, UUID userId) {
        super(HttpStatus.CONFLICT, "coupon-already-redeemed", "Coupon already redeemed",
                "User " + userId + " has already redeemed coupon " + code);
    }
}
