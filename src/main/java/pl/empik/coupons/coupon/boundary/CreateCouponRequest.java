package pl.empik.coupons.coupon.boundary;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCouponRequest(
        @NotBlank
        @Size(max = 64)
        String code,

        @Min(1)
        @Max(1_000_000)
        int maxUsage,

        @NotBlank
        @Pattern(regexp = "^[A-Za-z]{2}$", message = "must use ISO 3166-1 alpha-2 format")
        String country
) {
}
