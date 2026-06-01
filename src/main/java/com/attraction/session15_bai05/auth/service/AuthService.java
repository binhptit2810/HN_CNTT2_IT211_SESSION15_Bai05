package com.attraction.session15_bai05.auth.service;

import com.attraction.session15_bai05.auth.entity.AppUser;
import com.attraction.session15_bai05.auth.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(String username, String rawPassword) {
        if (appUserRepository.existsByUsername(username)) {
            throw new UsernameAlreadyExistsException(username);
        }
        String encodedPassword = passwordEncoder.encode(rawPassword);
        AppUser user = new AppUser(username, encodedPassword);
        appUserRepository.save(user);
    }

    public boolean authenticate(String username, String rawPassword) {
        return appUserRepository.findByUsername(username)
                .filter(user -> passwordEncoder.matches(rawPassword, user.getPasswordHash()))
                .isPresent();
    }
}

