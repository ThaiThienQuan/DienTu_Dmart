package com.dmart.dmart.controller;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dmart.dmart.service.AccountService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AccountService accountService;

    public AuthController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken(), "headerName", token.getHeaderName());
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        return accountService.getCurrentUser(authentication);
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Registration request) {
        return accountService.register(
                request.username(),
                request.password(),
                request.confirmPassword(),
                request.fullname(),
                request.email());
    }

    @PutMapping("/profile")
    public Map<String, Object> updateProfile(Authentication authentication,
            @RequestBody ProfileUpdate request) {
        accountService.updateProfileAndPassword(
                authentication.getName(),
                request.fullname(),
                request.email(),
                request.currentPassword(),
                request.newPassword(),
                request.confirmPassword());
        return Map.of("success", true, "updatedAt", LocalDateTime.now().toString());
    }

    public record Registration(String username, String password, String confirmPassword,
            String fullname, String email) {}
    public record ProfileUpdate(String fullname, String email,
            String currentPassword, String newPassword, String confirmPassword) {}
}