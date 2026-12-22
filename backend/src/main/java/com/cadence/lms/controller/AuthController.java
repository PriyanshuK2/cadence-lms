package com.cadence.lms.controller;

import com.cadence.lms.dto.LmsDtos.*;
import com.cadence.lms.security.CustomUserDetails;
import com.cadence.lms.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserDto me(@AuthenticationPrincipal CustomUserDetails user) {
        return authService.getProfile(user.getId());
    }

    @PutMapping("/profile")
    public UserDto updateProfile(@AuthenticationPrincipal CustomUserDetails user,
                                 @Valid @RequestBody ProfileUpdateRequest request) {
        return authService.updateProfile(user.getId(), request);
    }
}
