package pl.empik.coupons.coupon.boundary;

import java.time.LocalDateTime;

import pl.empik.coupons.coupon.entity.Coupon;

public record CreateCouponResponse(
        String code,
        LocalDateTime createdAt,
        int maxUsage,
        int currentUsage,
        String country
) {

    public static CreateCouponResponse from(Coupon coupon) {
        return new CreateCouponResponse(
                coupon.getCode(),
                coupon.getCreatedAt(),
                coupon.getMaxUsage(),
                coupon.getCurrentUsage(),
                coupon.getCountry()
        );
    }
}
