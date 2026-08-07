package com.rewardpoint.system.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.util.UUID;

@Entity
@Table(name = "point_accounts")
public class PointAccountEntity {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "available_points", nullable = false)
    private long availablePoints;

    @Version
    private long version;

    protected PointAccountEntity() {
    }

    public PointAccountEntity(UUID userId, long availablePoints) {
        this.userId = userId;
        this.availablePoints = availablePoints;
    }

    public UUID getUserId() {
        return userId;
    }

    public long getAvailablePoints() {
        return availablePoints;
    }

    public void setAvailablePoints(long availablePoints) {
        this.availablePoints = availablePoints;
    }
}
