package com.rewardpoint.system.domain.reward;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PointAccountTest {

    private final UUID userId = UUID.randomUUID();

    @Test
    void creditsAndDebitsWithoutGoingNegative() {
        PointAccount account = new PointAccount(userId, 100).credit(50).debit(75);

        assertThat(account.availablePoints()).isEqualTo(75);
    }

    @Test
    void rejectsDebitAboveBalance() {
        assertThatThrownBy(() -> new PointAccount(userId, 100).debit(101))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Insufficient");
    }
}
