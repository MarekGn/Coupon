package pl.empik.coupons.coupon.entity;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CouponRepository extends JpaRepository<Coupon, UUID> {

    Optional<Coupon> findByCode(String code);

    @Modifying
    @Query("""
            update Coupon c
            set c.currentUsage = c.currentUsage + 1
            where c.id = :couponId
              and c.currentUsage < c.maxUsage
            """)
    int incrementUsageIfAvailable(@Param("couponId") UUID couponId);
}
