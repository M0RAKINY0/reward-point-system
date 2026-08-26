package com.rewardpoint.system.interfaces.rest;

import com.rewardpoint.system.application.command.AuthRequestMetadata;
import com.rewardpoint.system.application.service.AuthenticationApplicationService;
import com.rewardpoint.system.interfaces.rest.dto.AccessTokenResponse;
import com.rewardpoint.system.interfaces.rest.dto.LoginRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationApplicationService authenticationService;
    private final RefreshTokenCookie refreshTokenCookie;

    public AuthController(
            AuthenticationApplicationService authenticationService,
            RefreshTokenCookie refreshTokenCookie) {
        this.authenticationService = authenticationService;
        this.refreshTokenCookie = refreshTokenCookie;
    }

    @PostMapping("/login")
    public AccessTokenResponse login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        var result = authenticationService.login(
                request.email(), request.password(), metadata(httpRequest));
        noStore(httpResponse);
        refreshTokenCookie.set(httpResponse, result.refreshToken(),
                java.time.Duration.between(java.time.Instant.now(), result.refreshTokenExpiresAt()));
        return AccessTokenResponse.from(result);
    }

    @PostMapping("/refresh")
    public AccessTokenResponse refresh(
            HttpServletRequest httpRequest,
        HttpServletResponse httpResponse) {
        var result = authenticationService.refresh(refreshTokenCookie.read(httpRequest), metadata(httpRequest));
        noStore(httpResponse);
        refreshTokenCookie.set(httpResponse, result.refreshToken(),
                java.time.Duration.between(java.time.Instant.now(), result.refreshTokenExpiresAt()));
        return AccessTokenResponse.from(result);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        authenticationService.logout(refreshTokenCookie.read(httpRequest));
        refreshTokenCookie.clear(httpResponse);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout-all")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> logoutAll(Authentication authentication, HttpServletResponse httpResponse) {
        authenticationService.logoutAll(UUID.fromString(authentication.getName()));
        refreshTokenCookie.clear(httpResponse);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    private AuthRequestMetadata metadata(HttpServletRequest request) {
        return AuthRequestMetadata.of(request.getHeader("User-Agent"), request.getRemoteAddr());
    }

    private void noStore(HttpServletResponse response) {
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        response.setHeader(HttpHeaders.PRAGMA, "no-cache");
    }
}
