package pl.empik.coupons.coupon.control;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pl.empik.coupons.coupon.entity.Coupon;
import pl.empik.coupons.coupon.entity.CouponRedemption;
import pl.empik.coupons.coupon.entity.CouponRedemptionRepository;
import pl.empik.coupons.coupon.entity.CouponRepository;
import pl.empik.coupons.coupon.error.CountryNotAllowedException;
import pl.empik.coupons.coupon.error.CouponAlreadyRedeemedException;
import pl.empik.coupons.coupon.error.CouponNotFoundException;
import pl.empik.coupons.coupon.error.CouponUsageLimitReachedException;
import pl.empik.coupons.coupon.error.DuplicateCouponCodeException;
import pl.empik.coupons.coupon.boundary.RedeemCouponResponse;
import pl.empik.coupons.ipgeo.control.IpGeoService;

@Service
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponRedemptionRepository couponRedemptionRepository;
    private final IpGeoService ipGeoService;

    public CouponService(
            CouponRepository couponRepository,
            CouponRedemptionRepository couponRedemptionRepository,
            IpGeoService ipGeoService
    ) {
        this.couponRepository = couponRepository;
        this.couponRedemptionRepository = couponRedemptionRepository;
        this.ipGeoService = ipGeoService;
    }

    @Transactional
    public Coupon createCoupon(String code, int maxUsage, String country) {
        Coupon coupon = new Coupon(UUID.randomUUID(), normalize(code), LocalDateTime.now(), maxUsage, normalize(country));
        try {
            return couponRepository.saveAndFlush(coupon);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateCouponCodeException(coupon.getCode());
        }
    }

    @Transactional
    public RedeemCouponResponse redeemCoupon(String code, UUID userId, String clientIp) {
        String normalizedCode = normalize(code);
        Coupon coupon = couponRepository.findByCode(normalizedCode)
                .orElseThrow(() -> new CouponNotFoundException(normalizedCode));

        String actualCountry = normalize(ipGeoService.resolve(clientIp));
        if (!coupon.getCountry().equals(actualCountry)) {
            throw new CountryNotAllowedException(coupon.getCode(), coupon.getCountry(), actualCountry);
        }

        int updatedRows = couponRepository.incrementUsageIfAvailable(coupon.getId());
        if (updatedRows == 0) {
            throw new CouponUsageLimitReachedException(coupon.getCode());
        }

        CouponRedemption redemption = new CouponRedemption(UUID.randomUUID(), coupon.getId(), userId, LocalDateTime.now());
        try {
            couponRedemptionRepository.saveAndFlush(redemption);
        } catch (DataIntegrityViolationException exception) {
            throw new CouponAlreadyRedeemedException(coupon.getCode(), userId);
        }

        return new RedeemCouponResponse(coupon.getCode(), userId, redemption.getRedeemedAt());
    }

    private static String normalize(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }
}
