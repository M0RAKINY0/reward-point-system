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
@Table(name = "redemptions", uniqueConstraints = @UniqueConstraint(name = "uk_redemption_user_idempotency", columnNames = {"user_id", "idempotency_key"}))
public class RedemptionEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;

    @Column(nullable = false)
    private long points;

    @Column(name = "amount_kobo", nullable = false)
    private long amountKobo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Currency currency;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "point_balance_after", nullable = false)
    private long pointBalanceAfter;

    @Column(name = "wallet_balance_after_kobo", nullable = false)
    private long walletBalanceAfterKobo;

    @Column(nullable = false)
    private Instant createdAt;

    protected RedemptionEntity() {
    }

    public RedemptionEntity(UUID id, UUID userId, String idempotencyKey, long points, long amountKobo,
                            Currency currency, String status, long pointBalanceAfter,
                            long walletBalanceAfterKobo, Instant createdAt) {
        this.id = id;
        this.userId = userId;
        this.idempotencyKey = idempotencyKey;
        this.points = points;
        this.amountKobo = amountKobo;
        this.currency = currency;
        this.status = status;
        this.pointBalanceAfter = pointBalanceAfter;
        this.walletBalanceAfterKobo = walletBalanceAfterKobo;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public long getPoints() { return points; }
    public long getAmountKobo() { return amountKobo; }
    public Currency getCurrency() { return currency; }
    public String getStatus() { return status; }
    public long getPointBalanceAfter() { return pointBalanceAfter; }
    public long getWalletBalanceAfterKobo() { return walletBalanceAfterKobo; }
    public Instant getCreatedAt() { return createdAt; }
}
