package com.rewardpoint.system.interfaces.rest;

import com.rewardpoint.system.application.command.CapturePurchaseCommand;
import com.rewardpoint.system.application.command.RedeemPointsCommand;
import com.rewardpoint.system.application.service.BalanceQueryService;
import com.rewardpoint.system.application.service.RewardApplicationService;
import com.rewardpoint.system.interfaces.rest.dto.CapturePurchaseRequest;
import com.rewardpoint.system.interfaces.rest.dto.PageResponse;
import com.rewardpoint.system.interfaces.rest.dto.PointBalanceResponse;
import com.rewardpoint.system.interfaces.rest.dto.PointTransactionResponse;
import com.rewardpoint.system.interfaces.rest.dto.PurchaseRewardResponse;
import com.rewardpoint.system.interfaces.rest.dto.RedeemPointsRequest;
import com.rewardpoint.system.interfaces.rest.dto.RedemptionResponse;
import com.rewardpoint.system.interfaces.rest.dto.WalletBalanceResponse;
import com.rewardpoint.system.interfaces.rest.dto.WalletTransactionResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users/{userId}")
public class RewardController {

    private final RewardApplicationService rewardService;
    private final BalanceQueryService balanceQueryService;

    public RewardController(RewardApplicationService rewardService, BalanceQueryService balanceQueryService) {
        this.rewardService = rewardService;
        this.balanceQueryService = balanceQueryService;
    }

    @PostMapping("/purchases")
    @PreAuthorize("@authorizationService.isOwner(#userId, authentication)")
    public ResponseEntity<PurchaseRewardResponse> capturePurchase(
            @PathVariable UUID userId,
            @Valid @RequestBody CapturePurchaseRequest request) {
        var result = rewardService.capturePurchase(userId,
                new CapturePurchaseCommand(request.purchaseId(), request.amountKobo(), request.currency()));
        return responseFor(result.replayed(), PurchaseRewardResponse.from(result));
    }

    @GetMapping("/points")
    @PreAuthorize("@authorizationService.isOwner(#userId, authentication)")
    public PointBalanceResponse getPoints(@PathVariable UUID userId) {
        return PointBalanceResponse.from(balanceQueryService.getPoints(userId));
    }

    @GetMapping("/points/transactions")
    @PreAuthorize("@authorizationService.isOwner(#userId, authentication)")
    public PageResponse<PointTransactionResponse> getPointTransactions(
            @PathVariable UUID userId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(balanceQueryService.getPointTransactions(userId, pageable), PointTransactionResponse::from);
    }

    @PostMapping("/redemptions")
    @PreAuthorize("@authorizationService.isOwner(#userId, authentication)")
    public ResponseEntity<RedemptionResponse> redeem(
            @PathVariable UUID userId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody RedeemPointsRequest request) {
        var result = rewardService.redeemPoints(userId, new RedeemPointsCommand(idempotencyKey, request.points()));
        return responseFor(result.replayed(), RedemptionResponse.from(result));
    }

    @GetMapping("/wallet")
    @PreAuthorize("@authorizationService.isOwner(#userId, authentication)")
    public WalletBalanceResponse getWallet(@PathVariable UUID userId) {
        return WalletBalanceResponse.from(balanceQueryService.getWallet(userId));
    }

    @GetMapping("/wallet/transactions")
    @PreAuthorize("@authorizationService.isOwner(#userId, authentication)")
    public PageResponse<WalletTransactionResponse> getWalletTransactions(
            @PathVariable UUID userId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(balanceQueryService.getWalletTransactions(userId, pageable), WalletTransactionResponse::from);
    }

    private <T> ResponseEntity<T> responseFor(boolean replayed, T body) {
        return ResponseEntity.status(replayed ? HttpStatus.OK : HttpStatus.CREATED)
                .header("Idempotency-Replayed", Boolean.toString(replayed))
                .body(body);
    }
}
