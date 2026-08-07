package com.rewardpoint.system.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "point_ledger")
public class PointLedgerEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 20)
    private String type;

    @Column(name = "points_delta", nullable = false)
    private long pointsDelta;

    @Column(name = "balance_after", nullable = false)
    private long balanceAfter;

    @Column(name = "reference_type", nullable = false, length = 30)
    private String referenceType;

    @Column(name = "reference_id", nullable = false, length = 100)
    private String referenceId;

    @Column(length = 255)
    private String description;

    @Column(nullable = false)
    private Instant createdAt;

    protected PointLedgerEntity() {
    }

    public PointLedgerEntity(UUID id, UUID userId, String type, long pointsDelta, long balanceAfter,
                             String referenceType, String referenceId, String description, Instant createdAt) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.pointsDelta = pointsDelta;
        this.balanceAfter = balanceAfter;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.description = description;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getType() { return type; }
    public long getPointsDelta() { return pointsDelta; }
    public long getBalanceAfter() { return balanceAfter; }
    public String getReferenceType() { return referenceType; }
    public String getReferenceId() { return referenceId; }
    public String getDescription() { return description; }
    public Instant getCreatedAt() { return createdAt; }
}
