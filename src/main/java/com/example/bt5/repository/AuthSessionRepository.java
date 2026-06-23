package com.example.bt5.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.bt5.entity.AuthSession;

@Repository
public interface AuthSessionRepository extends JpaRepository<AuthSession, Long> {
    List<AuthSession> findAllByFanIdAndRevokedFalseAndExpiredFalse(Long fanId);
}
