package com.example.bt5.service;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.bt5.dto.AuthResponse;
import com.example.bt5.dto.LoginRequest;
import com.example.bt5.dto.MessageResponse;
import com.example.bt5.dto.RefreshTokenRequest;
import com.example.bt5.entity.AuthSession;
import com.example.bt5.entity.FanAccount;
import com.example.bt5.repository.AuthSessionRepository;
import com.example.bt5.repository.FanAccountRepository;
import com.example.bt5.security.JwtService;

@Service
@RequiredArgsConstructor
public class ConcertAuthService {
    private final AuthenticationManager authenticationManager;
    private final FanAccountRepository fanAccountRepository;
    private final AuthSessionRepository authSessionRepository;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        } catch (BadCredentialsException ex) {
            throw new IllegalArgumentException("Sai email hoặc mật khẩu");
        }
        FanAccount fanAccount = fanAccountRepository.findByEmail(request.email()).orElseThrow();
        revokeAll(fanAccount);
        AuthSession session = authSessionRepository.save(AuthSession.builder()
                .refreshTokenValue("pending")
                .revoked(false)
                .expired(false)
                .fan(fanAccount)
                .createdAt(LocalDateTime.now())
                .build());
        String accessToken = jwtService.generateAccessToken(fanAccount, session.getId());
        String refreshToken = jwtService.generateRefreshToken(fanAccount, session.getId());
        session.setRefreshTokenValue(refreshToken);
        authSessionRepository.save(session);
        return new AuthResponse(accessToken, refreshToken, "Đăng nhập thành công");
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        String email = jwtService.extractUsername(request.refreshToken());
        Long sessionId = jwtService.extractSessionId(request.refreshToken());
        FanAccount fanAccount = fanAccountRepository.findByEmail(email).orElseThrow();
        AuthSession session = authSessionRepository.findById(sessionId)
                .filter(item -> !item.isRevoked() && !item.isExpired())
                .filter(item -> item.getRefreshTokenValue().equals(request.refreshToken()))
                .orElseThrow(() -> new IllegalArgumentException("Refresh Token không hợp lệ"));
        if (!jwtService.isTokenValid(request.refreshToken(), fanAccount)) {
            session.setExpired(true);
            authSessionRepository.save(session);
            throw new IllegalArgumentException("Refresh Token đã hết hạn");
        }
        String accessToken = jwtService.generateAccessToken(fanAccount, session.getId());
        return new AuthResponse(accessToken, request.refreshToken(), "Cấp mới Access Token thành công");
    }

    public MessageResponse logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            FanAccount fanAccount = fanAccountRepository.findByEmail(authentication.getName()).orElseThrow();
            revokeAll(fanAccount);
        }
        SecurityContextHolder.clearContext();
        return new MessageResponse("Đăng xuất thành công");
    }

    private void revokeAll(FanAccount fanAccount) {
        List<AuthSession> sessions = authSessionRepository.findAllByFanIdAndRevokedFalseAndExpiredFalse(fanAccount.getId());
        sessions.stream().forEach(session -> {
            session.setRevoked(true);
            session.setExpired(true);
        });
        authSessionRepository.saveAll(sessions);
    }
}
