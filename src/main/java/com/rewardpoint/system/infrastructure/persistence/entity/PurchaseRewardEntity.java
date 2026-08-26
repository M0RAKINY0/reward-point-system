package com.rewardpoint.system.infrastructure.persistence.entity;

import com.rewardpoint.system.domain.common.Currency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "purchase_rewards", uniqueConstraints = @UniqueConstraint(name = "uk_purchase_user_purchase", columnNames = {"user_id", "purchase_id"}))
public class PurchaseRewardEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "purchase_id", nullable = false, length = 100)
    private String purchaseId;

    @Column(name = "amount_kobo", nullable = false)
    private long amountKobo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Currency currency;

    @Column(name = "points_awarded", nullable = false)
    private long pointsAwarded;

    @Column(name = "points_balance_after", nullable = false)
    private long pointsBalanceAfter;

    @Column(nullable = false)
    private Instant createdAt;

    protected PurchaseRewardEntity() {
    }

    public PurchaseRewardEntity(UUID id, UUID userId, String purchaseId, long amountKobo, Currency currency,
                                long pointsAwarded, long pointsBalanceAfter, Instant createdAt) {
        this.id = id;
        this.userId = userId;
        this.purchaseId = purchaseId;
        this.amountKobo = amountKobo;
        this.currency = currency;
        this.pointsAwarded = pointsAwarded;
        this.pointsBalanceAfter = pointsBalanceAfter;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getPurchaseId() { return purchaseId; }
    public long getAmountKobo() { return amountKobo; }
    public Currency getCurrency() { return currency; }
    public long getPointsAwarded() { return pointsAwarded; }
    public long getPointsBalanceAfter() { return pointsBalanceAfter; }
    public Instant getCreatedAt() { return createdAt; }
}
