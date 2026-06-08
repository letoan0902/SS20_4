package org.example.ss20_4.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.ss20_4.dto.AuthResponse;
import org.example.ss20_4.dto.LoginRequest;
import org.example.ss20_4.dto.MessageResponse;
import org.example.ss20_4.dto.RefreshTokenRequest;
import org.example.ss20_4.entity.Student;
import org.example.ss20_4.service.AuthService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/elearning/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request);
    }

    @PostMapping("/logout")
    public MessageResponse logout(Authentication authentication) {
        return authService.logout((Student) authentication.getPrincipal());
    }
}
