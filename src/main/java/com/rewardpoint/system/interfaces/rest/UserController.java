package com.rewardpoint.system.interfaces.rest;

import com.rewardpoint.system.application.service.UserApplicationService;
import com.rewardpoint.system.application.service.AuthenticationApplicationService;
import com.rewardpoint.system.interfaces.rest.dto.CreateUserRequest;
import com.rewardpoint.system.interfaces.rest.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserApplicationService userService;
    private final AuthenticationApplicationService authenticationService;

    public UserController(
            UserApplicationService userService,
            AuthenticationApplicationService authenticationService) {
        this.userService = userService;
        this.authenticationService = authenticationService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UserResponse.from(authenticationService.registerUser(
                        request.displayName(), request.email(), request.password())));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("@authorizationService.isOwner(#userId, authentication)")
    public UserResponse getUser(@PathVariable UUID userId) {
        return UserResponse.from(userService.getUser(userId));
    }
}
