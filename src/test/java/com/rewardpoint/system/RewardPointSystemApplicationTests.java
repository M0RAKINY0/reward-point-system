package com.rewardpoint.system;

import com.rewardpoint.system.application.command.CapturePurchaseCommand;
import com.rewardpoint.system.application.command.RedeemPointsCommand;
import com.rewardpoint.system.application.exception.InsufficientPointsException;
import com.rewardpoint.system.application.service.BalanceQueryService;
import com.rewardpoint.system.application.service.RewardApplicationService;
import com.rewardpoint.system.application.service.UserApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
class RewardPointSystemApplicationTests {

    @Autowired
    private UserApplicationService userService;

    @Autowired
    private RewardApplicationService rewardService;

    @Autowired
    private BalanceQueryService balanceQueryService;

    @Test
    void contextLoadsAndCompletesEarnAndRedeemFlow() {
        var user = userService.createUser("Integration User " + UUID.randomUUID());

        var purchase = rewardService.capturePurchase(user.id(),
                new CapturePurchaseCommand("integration-purchase-" + UUID.randomUUID(), 1_000_000, "NGN"));
        var redemption = rewardService.redeemPoints(user.id(),
                new RedeemPointsCommand("integration-redemption-" + UUID.randomUUID(), 100));

        assertThat(purchase.reward().pointsAwarded()).isEqualTo(100);
        assertThat(redemption.redemption().amountKobo()).isEqualTo(100);
        assertThat(balanceQueryService.getPoints(user.id()).availablePoints()).isZero();
        assertThat(balanceQueryService.getWallet(user.id()).balanceKobo()).isEqualTo(100);
    }

    @Test
    void concurrentRedemptionsCannotOverspendPoints() throws Exception {
        var user = userService.createUser("Concurrent User " + UUID.randomUUID());
        rewardService.capturePurchase(user.id(),
                new CapturePurchaseCommand("concurrent-purchase-" + UUID.randomUUID(), 1_000_000, "NGN"));

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> first = executor.submit(() -> redeemSuccessfully(user.id(), "concurrent-1-" + UUID.randomUUID()));
            Future<Boolean> second = executor.submit(() -> redeemSuccessfully(user.id(), "concurrent-2-" + UUID.randomUUID()));

            assertThat(first.get(30, TimeUnit.SECONDS) ^ second.get(30, TimeUnit.SECONDS)).isTrue();
            assertThat(balanceQueryService.getPoints(user.id()).availablePoints()).isZero();
            assertThat(balanceQueryService.getWallet(user.id()).balanceKobo()).isEqualTo(100);
        } finally {
            executor.shutdownNow();
        }
    }

    private boolean redeemSuccessfully(UUID userId, String key) {
        try {
            rewardService.redeemPoints(userId, new RedeemPointsCommand(key, 100));
            return true;
        } catch (InsufficientPointsException exception) {
            return false;
        }
    }
}
