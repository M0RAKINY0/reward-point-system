package com.rewardpoint.system.infrastructure.persistence.entity;

import com.rewardpoint.system.domain.common.Currency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "wallet_ledger")
public class WalletLedgerEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 20)
    private String type;

    @Column(name = "amount_kobo", nullable = false)
    private long amountKobo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Currency currency;

    @Column(name = "balance_after_kobo", nullable = false)
    private long balanceAfterKobo;

    @Column(name = "reference_type", nullable = false, length = 30)
    private String referenceType;

    @Column(name = "reference_id", nullable = false, length = 100)
    private String referenceId;

    @Column(length = 255)
    private String description;

    @Column(nullable = false)
    private Instant createdAt;

    protected WalletLedgerEntity() {
    }

    public WalletLedgerEntity(UUID id, UUID userId, String type, long amountKobo, Currency currency,
                              long balanceAfterKobo, String referenceType, String referenceId,
                              String description, Instant createdAt) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.amountKobo = amountKobo;
        this.currency = currency;
        this.balanceAfterKobo = balanceAfterKobo;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.description = description;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getType() { return type; }
    public long getAmountKobo() { return amountKobo; }
    public Currency getCurrency() { return currency; }
    public long getBalanceAfterKobo() { return balanceAfterKobo; }
    public String getReferenceType() { return referenceType; }
    public String getReferenceId() { return referenceId; }
    public String getDescription() { return description; }
    public Instant getCreatedAt() { return createdAt; }
}
