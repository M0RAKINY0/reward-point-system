package com.rewardpoint.system.infrastructure.persistence.entity;

import com.rewardpoint.system.domain.common.Currency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.util.UUID;

@Entity
@Table(name = "wallet_accounts")
public class WalletAccountEntity {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Currency currency;

    @Column(name = "balance_kobo", nullable = false)
    private long balanceKobo;

    @Version
    private long version;

    protected WalletAccountEntity() {
    }

    public WalletAccountEntity(UUID userId, Currency currency, long balanceKobo) {
        this.userId = userId;
        this.currency = currency;
        this.balanceKobo = balanceKobo;
    }

    public UUID getUserId() {
        return userId;
    }

    public Currency getCurrency() {
        return currency;
    }

    public long getBalanceKobo() {
        return balanceKobo;
    }

    public void setBalanceKobo(long balanceKobo) {
        this.balanceKobo = balanceKobo;
    }
}
