package pl.empik.coupons.coupon.boundary;

import java.time.LocalDateTime;
import java.util.UUID;

public record RedeemCouponResponse(
        String code,
        UUID userId,
        LocalDateTime redeemedAt
) {
}
