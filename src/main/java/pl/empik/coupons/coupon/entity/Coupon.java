package pl.empik.coupons.coupon.entity;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "coupons")
public class Coupon {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private int maxUsage;

    @Column(nullable = false)
    private int currentUsage;

    @Column(nullable = false, length = 2)
    private String country;

    protected Coupon() {
    }

    public Coupon(UUID id, String code, LocalDateTime createdAt, int maxUsage, String country) {
        this.id = id;
        this.code = code;
        this.createdAt = createdAt;
        this.maxUsage = maxUsage;
        this.currentUsage = 0;
        this.country = country;
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public int getMaxUsage() {
        return maxUsage;
    }

    public int getCurrentUsage() {
        return currentUsage;
    }

    public String getCountry() {
        return country;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Coupon coupon = (Coupon) o;
        return Objects.equals(id, coupon.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
