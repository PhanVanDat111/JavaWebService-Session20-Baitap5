package com.example.bt5.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bt5.dto.AuthResponse;
import com.example.bt5.dto.LoginRequest;
import com.example.bt5.dto.MessageResponse;
import com.example.bt5.dto.RefreshTokenRequest;
import com.example.bt5.service.ConcertAuthService;

@RestController
@RequestMapping("/api/concert/auth")
@RequiredArgsConstructor
public class ConcertAuthController {
    private final ConcertAuthService concertAuthService;

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return concertAuthService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@RequestBody RefreshTokenRequest request) {
        return concertAuthService.refresh(request);
    }

    @PostMapping("/logout")
    public MessageResponse logout() {
        return concertAuthService.logout();
    }
}
