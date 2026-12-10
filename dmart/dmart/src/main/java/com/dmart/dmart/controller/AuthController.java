package com.dmart.dmart.controller;

import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import com.dmart.dmart.entity.Account;
import com.dmart.dmart.entity.Authority;
import com.dmart.dmart.repository.AccountRepository;
import com.dmart.dmart.repository.AuthorityRepository;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AccountRepository accounts;
    private final AuthorityRepository authorities;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AccountRepository accounts, AuthorityRepository authorities,
            PasswordEncoder passwordEncoder) {
        this.accounts = accounts;
        this.authorities = authorities;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken(), "headerName", token.getHeaderName());
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return Map.of("authenticated", false);
        }
        Account account = accounts.findById(authentication.getName()).orElseThrow();
        return Map.of("authenticated", true, "username", account.getUsername(),
                "fullname", account.getFullname(), "email", account.getEmail(),
                "roles", authentication.getAuthorities().stream()
                        .map(Object::toString).toList());
    }

    @PostMapping("/register")
    @Transactional
    public Map<String, Object> register(@RequestBody Registration request) {
        if (request.username() == null || request.username().isBlank()
                || request.username().length() > 50
                || request.fullname() == null || request.fullname().isBlank()
                || request.fullname().length() > 50
                || request.email() == null || request.email().isBlank()
                || request.email().length() > 50
                || !request.email().contains("@")
                || request.password() == null || request.password().length() < 8
                || request.password().length() > 128) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Thông tin đăng ký không hợp lệ");
        }
        String username = request.username().trim();
        if (accounts.existsById(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Tên đăng nhập đã tồn tại");
        }
        Account account = new Account();
        account.setUsername(username);
        account.setPassword(passwordEncoder.encode(request.password()));
        account.setFullname(request.fullname().trim());
        account.setEmail(request.email().trim());
        accounts.save(account);
        Authority authority = new Authority();
        authority.setUsername(username);
        authority.setRoleId("CUST");
        authorities.save(authority);
        return Map.of("success", true, "username", username);
    }

    @PutMapping("/profile")
    @Transactional
    public Map<String, Object> updateProfile(Authentication authentication,
            @RequestBody ProfileUpdate request) {
        Account account = accounts.findById(authentication.getName()).orElseThrow();
        if (request.fullname() == null || request.fullname().isBlank()
                || request.fullname().length() > 50 || request.email() == null
                || request.email().isBlank() || request.email().length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Họ tên hoặc email không hợp lệ");
        }
        account.setFullname(request.fullname().trim());
        account.setEmail(request.email().trim());
        if (request.newPassword() != null && !request.newPassword().isBlank()) {
            if (request.currentPassword() == null
                    || !passwordEncoder.matches(request.currentPassword(), account.getPassword())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Mật khẩu hiện tại không đúng");
            }
            if (request.newPassword().length() < 8) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Mật khẩu mới phải có ít nhất 8 ký tự");
            }
            if (request.newPassword().length() > 128) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Mật khẩu mới không được quá 128 ký tự");
            }
            account.setPassword(passwordEncoder.encode(request.newPassword()));
        }
        accounts.save(account);
        return Map.of("success", true, "updatedAt", LocalDateTime.now().toString());
    }

    public record Registration(String username, String password, String fullname, String email) {}
    public record ProfileUpdate(String fullname, String email,
            String currentPassword, String newPassword) {}
}
