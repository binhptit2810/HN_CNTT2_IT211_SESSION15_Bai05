package com.attraction.session15_bai05.auth.controller;

import com.attraction.session15_bai05.auth.dto.AuthResponse;
import com.attraction.session15_bai05.auth.dto.LoginRequest;
import com.attraction.session15_bai05.auth.dto.RegisterRequest;
import com.attraction.session15_bai05.auth.service.AuthService;
import com.attraction.session15_bai05.auth.service.UsernameAlreadyExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        if (isBlank(request.username()) || isBlank(request.password())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponse(false, "username and password are required"));
        }
        try {
            authService.register(request.username(), request.password());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new AuthResponse(true, "registered successfully"));
        } catch (UsernameAlreadyExistsException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new AuthResponse(false, "username already exists"));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        if (isBlank(request.username()) || isBlank(request.password())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponse(false, "username and password are required"));
        }
        boolean authenticated = authService.authenticate(request.username(), request.password());
        if (authenticated) {
            return ResponseEntity.ok(new AuthResponse(true, "login successful"));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new AuthResponse(false, "invalid credentials"));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}

