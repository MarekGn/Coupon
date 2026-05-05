package pl.empik.coupons.coupon.boundary;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import pl.empik.coupons.coupon.control.CouponService;
import pl.empik.coupons.coupon.entity.Coupon;
import pl.empik.coupons.shared.control.ClientIpExtractor;

@RestController
@RequestMapping("/api/v1/coupons")
public class CouponController {

    private final CouponService couponService;
    private final ClientIpExtractor clientIpExtractor;

    public CouponController(CouponService couponService, ClientIpExtractor clientIpExtractor) {
        this.couponService = couponService;
        this.clientIpExtractor = clientIpExtractor;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateCouponResponse createCoupon(@Valid @RequestBody CreateCouponRequest request) {
        Coupon coupon = couponService.createCoupon(request.code(), request.maxUsage(), request.country());
        return CreateCouponResponse.from(coupon);
    }

    @PostMapping("/redeem")
    public RedeemCouponResponse redeemCoupon(
            @Valid @RequestBody RedeemCouponRequest request,
            HttpServletRequest servletRequest
    ) {
        String clientIp = clientIpExtractor.extract(servletRequest);
        return couponService.redeemCoupon(request.code(), request.userId(), clientIp);
    }
}
