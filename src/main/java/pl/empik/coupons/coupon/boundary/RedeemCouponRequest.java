package pl.empik.coupons.coupon.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RedeemCouponRequest(
        @NotBlank
        @Size(max = 64)
        String code,

        @NotNull
        UUID userId
) {
}
