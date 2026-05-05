package pl.empik.coupons.coupon.entity;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "coupon_redemptions")
public class CouponRedemption {

    @Id
    private UUID id;

    @Column(name = "coupon_id", nullable = false)
    private UUID couponId;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private LocalDateTime redeemedAt;

    protected CouponRedemption() {
    }

    public CouponRedemption(UUID id, UUID couponId, UUID userId, LocalDateTime redeemedAt) {
        this.id = id;
        this.couponId = couponId;
        this.userId = userId;
        this.redeemedAt = redeemedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCouponId() {
        return couponId;
    }

    public UUID getUserId() {
        return userId;
    }

    public LocalDateTime getRedeemedAt() {
        return redeemedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        CouponRedemption that = (CouponRedemption) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
