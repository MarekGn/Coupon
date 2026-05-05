package pl.empik.coupons.coupon.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import pl.empik.coupons.coupon.entity.Coupon;
import pl.empik.coupons.coupon.entity.CouponRedemption;
import pl.empik.coupons.coupon.entity.CouponRedemptionRepository;
import pl.empik.coupons.coupon.entity.CouponRepository;
import pl.empik.coupons.coupon.error.CountryNotAllowedException;
import pl.empik.coupons.coupon.error.CouponAlreadyRedeemedException;
import pl.empik.coupons.coupon.error.CouponNotFoundException;
import pl.empik.coupons.coupon.error.CouponUsageLimitReachedException;
import pl.empik.coupons.coupon.error.DuplicateCouponCodeException;
import pl.empik.coupons.ipgeo.control.IpGeoService;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    private static final String IP = "83.0.0.1";

    @Mock
    private CouponRepository couponRepository;

    @Mock
    private CouponRedemptionRepository couponRedemptionRepository;

    @Mock
    private IpGeoService ipGeoService;

    @InjectMocks
    private CouponService sut;

    @Test
    void redeemNormalisesCodeAndPersistsRedemptionOnHappyPath() {
        UUID couponId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Coupon coupon = new Coupon(couponId, "WIOSNA", LocalDateTime.now(), 5, "PL");
        when(couponRepository.findByCode("WIOSNA")).thenReturn(Optional.of(coupon));
        when(ipGeoService.resolve(IP)).thenReturn("PL");
        when(couponRepository.incrementUsageIfAvailable(couponId)).thenReturn(1);

        sut.redeemCoupon("  wiosna  ", userId, IP);

        ArgumentCaptor<CouponRedemption> captor = ArgumentCaptor.forClass(CouponRedemption.class);
        verify(couponRedemptionRepository).saveAndFlush(captor.capture());
        CouponRedemption persisted = captor.getValue();
        assertThat(persisted.getCouponId()).isEqualTo(couponId);
        assertThat(persisted.getUserId()).isEqualTo(userId);
    }

    @Test
    void redeemThrowsNotFoundForUnknownCode() {
        when(couponRepository.findByCode("WIOSNA")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sut.redeemCoupon("wiosna", UUID.randomUUID(), IP))
                .isInstanceOf(CouponNotFoundException.class);

        verify(couponRepository, never()).incrementUsageIfAvailable(any());
        verify(couponRedemptionRepository, never()).saveAndFlush(any(CouponRedemption.class));
    }

    @Test
    void redeemThrowsCountryNotAllowedAndDoesNotIncrement() {
        UUID couponId = UUID.randomUUID();
        Coupon coupon = new Coupon(couponId, "WIOSNA", LocalDateTime.now(), 5, "PL");
        when(couponRepository.findByCode("WIOSNA")).thenReturn(Optional.of(coupon));
        when(ipGeoService.resolve(IP)).thenReturn("DE");

        assertThatThrownBy(() -> sut.redeemCoupon("wiosna", UUID.randomUUID(), IP))
                .isInstanceOf(CountryNotAllowedException.class);

        verify(couponRepository, never()).incrementUsageIfAvailable(any());
        verify(couponRedemptionRepository, never()).saveAndFlush(any(CouponRedemption.class));
    }

    @Test
    void redeemThrowsLimitReachedAndDoesNotPersistRedemption() {
        UUID couponId = UUID.randomUUID();
        Coupon coupon = new Coupon(couponId, "WIOSNA", LocalDateTime.now(), 1, "PL");
        when(couponRepository.findByCode("WIOSNA")).thenReturn(Optional.of(coupon));
        when(ipGeoService.resolve(IP)).thenReturn("PL");
        when(couponRepository.incrementUsageIfAvailable(couponId)).thenReturn(0);

        assertThatThrownBy(() -> sut.redeemCoupon("wiosna", UUID.randomUUID(), IP))
                .isInstanceOf(CouponUsageLimitReachedException.class);

        verify(couponRedemptionRepository, never()).saveAndFlush(any(CouponRedemption.class));
    }

    @Test
    void redeemThrowsAlreadyRedeemedWhenRedemptionInsertHitsUniqueViolation() {
        UUID couponId = UUID.randomUUID();
        Coupon coupon = new Coupon(couponId, "WIOSNA", LocalDateTime.now(), 5, "PL");
        when(couponRepository.findByCode("WIOSNA")).thenReturn(Optional.of(coupon));
        when(ipGeoService.resolve(IP)).thenReturn("PL");
        when(couponRepository.incrementUsageIfAvailable(couponId)).thenReturn(1);
        when(couponRedemptionRepository.saveAndFlush(any(CouponRedemption.class)))
                .thenThrow(new DataIntegrityViolationException("uq_coupon_redemptions_coupon_user"));

        assertThatThrownBy(() -> sut.redeemCoupon("wiosna", UUID.randomUUID(), IP))
                .isInstanceOf(CouponAlreadyRedeemedException.class);
    }

    @Test
    void createThrowsDuplicateOnUniqueViolation() {
        when(couponRepository.saveAndFlush(any(Coupon.class)))
                .thenThrow(new DataIntegrityViolationException("uq_coupons_code"));

        assertThatThrownBy(() -> sut.createCoupon("WIOSNA", 5, "PL"))
                .isInstanceOf(DuplicateCouponCodeException.class);
    }
}
