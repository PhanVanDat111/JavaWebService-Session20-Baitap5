package com.example.bt5.service;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.bt5.repository.FanAccountRepository;

@Service
@RequiredArgsConstructor
public class FanDetailsService implements UserDetailsService {
    private final FanAccountRepository fanAccountRepository;

    @Override
   public UserDetails loadUserByUsername(String email) {
        return fanAccountRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy fan"));
    }
}
