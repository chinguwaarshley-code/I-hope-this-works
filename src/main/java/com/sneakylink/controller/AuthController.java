package com.sneakylink.controller;

import com.sneakylink.dto.AuthRequest;
import com.sneakylink.dto.AuthResponse;
import com.sneakylink.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/session")
    public AuthResponse session(HttpSession session) {
        return authService.currentSession(session);
    }

    @PostMapping("/role")
    public ResponseEntity<AuthResponse> selectRole(@Valid @RequestBody AuthRequest request, HttpSession session) {
        AuthResponse response = authService.authenticate(request, session);
        if (!response.authenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public AuthResponse logout(HttpSession session) {
        authService.logout(session);
        return authService.currentSession(session);
    }
}
