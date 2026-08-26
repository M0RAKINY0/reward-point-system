package com.rewardpoint.system;

import com.rewardpoint.system.application.command.CapturePurchaseCommand;
import com.rewardpoint.system.application.command.AuthRequestMetadata;
import com.rewardpoint.system.application.command.RedeemPointsCommand;
import com.rewardpoint.system.application.exception.InsufficientPointsException;
import com.rewardpoint.system.application.exception.InvalidRefreshTokenException;
import com.rewardpoint.system.application.service.AuthenticationApplicationService;
import com.rewardpoint.system.application.service.BalanceQueryService;
import com.rewardpoint.system.application.service.RewardApplicationService;
import com.rewardpoint.system.application.service.UserApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class RewardPointSystemApplicationTests {

    @Autowired
    private UserApplicationService userService;

    @Autowired
    private RewardApplicationService rewardService;

    @Autowired
    private BalanceQueryService balanceQueryService;

    @Autowired
    private AuthenticationApplicationService authenticationService;

    @LocalServerPort
    private int port;

    private final HttpClient httpClient = HttpClient.newHttpClient();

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

    @Test
    void authenticatedUsersCanOnlyAccessTheirOwnResources() throws Exception {
        String password = "CorrectHorseBattery1";
        String ownerEmail = "owner-" + UUID.randomUUID() + "@example.test";
        String otherEmail = "other-" + UUID.randomUUID() + "@example.test";
        var owner = authenticationService.registerUser(
                "Owner " + UUID.randomUUID(), ownerEmail, password);
        var other = authenticationService.registerUser(
                "Other " + UUID.randomUUID(), otherEmail, password);
        var login = authenticationService.login(
                ownerEmail, password,
                AuthRequestMetadata.of("integration-test", "127.0.0.1"));

        HttpResponse<String> ownResponse = getUser(owner.id(), login.accessToken());
        HttpResponse<String> otherResponse = getUser(other.id(), login.accessToken());
        HttpResponse<String> anonymousResponse = getUser(owner.id(), null);

        assertThat(ownResponse.statusCode()).isEqualTo(200);
        assertThat(otherResponse.statusCode()).isEqualTo(403);
        assertThat(anonymousResponse.statusCode()).isEqualTo(401);
    }

    @Test
    void refreshRotationDetectsReuseAndRevokesTheSession() throws Exception {
        String email = "rotation-" + UUID.randomUUID() + "@example.test";
        String password = "CorrectHorseBattery1";
        var user = authenticationService.registerUser("Rotation User", email, password);
        var first = authenticationService.login(
                email, password, AuthRequestMetadata.of("integration-test", "127.0.0.1"));

        var rotated = authenticationService.refresh(
                first.refreshToken(), AuthRequestMetadata.of("integration-test", "127.0.0.1"));

        assertThat(rotated.refreshToken()).isNotEqualTo(first.refreshToken());
        assertThatThrownBy(() -> authenticationService.refresh(
                first.refreshToken(), AuthRequestMetadata.of("integration-test", "127.0.0.1")))
                .isInstanceOf(InvalidRefreshTokenException.class);

        HttpResponse<String> revokedAccessResponse = getUser(user.id(), rotated.accessToken());
        assertThat(revokedAccessResponse.statusCode()).isEqualTo(401);
    }

    private HttpResponse<String> getUser(UUID userId, String accessToken) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/users/" + userId))
                .GET();
        if (accessToken != null) {
            request.header("Authorization", "Bearer " + accessToken);
        }
        return httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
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
