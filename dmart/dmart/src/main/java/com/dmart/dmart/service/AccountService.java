package com.dmart.dmart.service;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.dmart.dmart.entity.Account;
import com.dmart.dmart.entity.Authority;
import com.dmart.dmart.entity.Role;
import com.dmart.dmart.repository.AccountRepository;
import com.dmart.dmart.repository.AuthorityRepository;
import com.dmart.dmart.repository.RoleRepository;

@Service
public class AccountService {
    private final AccountRepository accounts;
    private final AuthorityRepository authorities;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AccountRepository accounts,
            AuthorityRepository authorities,
            RoleRepository roles,
            PasswordEncoder passwordEncoder) {
        this.accounts = accounts;
        this.authorities = authorities;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
    }

    public Map<String, Object> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return Map.of("authenticated", false);
        }
        Account account = accounts.findById(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"));

        List<String> grantedRoles = authentication.getAuthorities().stream()
                .map(Object::toString)
                .toList();

        return Map.of(
                "authenticated", true,
                "username", account.getUsername(),
                "fullname", account.getFullname(),
                "email", account.getEmail(),
                "roles", grantedRoles
        );
    }

    @Transactional
    public Map<String, Object> register(String rawUsername, String rawPassword,
            String confirmPassword, String rawFullname, String rawEmail) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        String fullname = rawFullname == null ? "" : rawFullname.trim();
        String email = rawEmail == null ? "" : rawEmail.trim();

        if (username.isBlank() || username.length() < 3 || username.length() > 50
                || username.contains(" ")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Tên đăng nhập phải từ 3–50 ký tự và không chứa khoảng trắng");
        }
        if (fullname.isBlank() || fullname.length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Họ tên không được để trống và tối đa 50 ký tự");
        }
        if (!isValidEmail(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Email không hợp lệ hoặc vượt quá 50 ký tự");
        }
        if (rawPassword == null || rawPassword.length() < 8 || rawPassword.length() > 128) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Mật khẩu phải có từ 8 đến 128 ký tự");
        }
        if (confirmPassword != null && !rawPassword.equals(confirmPassword)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Xác nhận mật khẩu không khớp");
        }
        if (accounts.existsById(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Tên đăng nhập đã tồn tại");
        }

        Account account = new Account();
        account.setUsername(username);
        account.setPassword(passwordEncoder.encode(rawPassword));
        account.setFullname(fullname);
        account.setEmail(email);
        accounts.save(account);

        Authority authority = new Authority();
        authority.setUsername(username);
        authority.setRoleId("CUST");
        authorities.save(authority);

        return Map.of("success", true, "username", username);
    }

    @Transactional
    public void updateProfileAndPassword(String username, String rawFullname, String rawEmail,
            String currentPassword, String newPassword, String confirmPassword) {
        Account account = accounts.findById(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"));

        String fullname = rawFullname == null ? "" : rawFullname.trim();
        String email = rawEmail == null ? "" : rawEmail.trim();

        if (fullname.isBlank() || fullname.length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Họ tên không được để trống và tối đa 50 ký tự");
        }
        if (!isValidEmail(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Email không hợp lệ hoặc vượt quá 50 ký tự");
        }

        account.setFullname(fullname);
        account.setEmail(email);

        if (newPassword != null && !newPassword.isBlank()) {
            if (currentPassword == null || currentPassword.isBlank()
                    || !passwordEncoder.matches(currentPassword, account.getPassword())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Mật khẩu hiện tại không đúng");
            }
            if (newPassword.length() < 8 || newPassword.length() > 128) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Mật khẩu mới phải có từ 8 đến 128 ký tự");
            }
            if (confirmPassword != null && !newPassword.equals(confirmPassword)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Xác nhận mật khẩu mới không khớp");
            }
            if (passwordEncoder.matches(newPassword, account.getPassword())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Mật khẩu mới không được trùng với mật khẩu hiện tại");
            }
            account.setPassword(passwordEncoder.encode(newPassword));
        }

        accounts.save(account);
    }

    @Transactional
    public AccountResponse createStaff(
            String rawUsername, String rawFullname, String rawEmail, String rawPassword, String rawRoleId) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        String fullname = rawFullname == null ? "" : rawFullname.trim();
        String email = rawEmail == null ? "" : rawEmail.trim();
        String roleId = rawRoleId == null ? "" : rawRoleId.trim().toUpperCase(Locale.ROOT);

        if (username.isBlank() || username.length() < 3 || username.length() > 50
                || username.contains(" ")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Tên đăng nhập phải từ 3–50 ký tự và không chứa khoảng trắng");
        }
        if (fullname.isBlank() || fullname.length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Họ tên không được để trống và tối đa 50 ký tự");
        }
        if (!isValidEmail(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Email không hợp lệ hoặc vượt quá 50 ký tự");
        }
        if (rawPassword == null || rawPassword.length() < 8 || rawPassword.length() > 128) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Mật khẩu phải có từ 8 đến 128 ký tự");
        }
        if (accounts.existsById(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Tên đăng nhập '" + username + "' đã tồn tại");
        }
        if (!List.of("STAFF", "STAF", "ADMIN").contains(roleId) || !roles.existsById(roleId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Vai trò không hợp lệ cho tài khoản nhân sự");
        }

        Account account = new Account();
        account.setUsername(username);
        account.setPassword(passwordEncoder.encode(rawPassword));
        account.setFullname(fullname);
        account.setEmail(email);
        accounts.save(account);

        Authority authority = new Authority();
        authority.setUsername(username);
        authority.setRoleId(roleId);
        authorities.save(authority);

        return new AccountResponse(username, fullname, email, List.of(roleId));
    }

    public record AccountResponse(String username, String fullname, String email, List<String> roles) {}

    public List<AccountResponse> listAllAccounts() {
        return accounts.findAll().stream()
                .map(account -> new AccountResponse(
                        account.getUsername(),
                        account.getFullname(),
                        account.getEmail(),
                        authorities.findByUsername(account.getUsername()).stream()
                                .map(Authority::getRoleId)
                                .toList()))
                .toList();
    }

    public List<Role> listAllRoles() {
        return roles.findAll();
    }

    @Transactional
    public void updateAccountRole(String targetUsername, String roleId, String currentAdmin) {
        if (!accounts.existsById(targetUsername) || roleId == null || !roles.existsById(roleId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Tài khoản hoặc vai trò không hợp lệ");
        }
        if (targetUsername.equalsIgnoreCase(currentAdmin)
                && !"ADMIN".equalsIgnoreCase(roleId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Không thể tự hạ quyền quản trị viên của chính bạn");
        }

        authorities.deleteAll(authorities.findByUsername(targetUsername));
        Authority authority = new Authority();
        authority.setUsername(targetUsername);
        authority.setRoleId(roleId);
        authorities.save(authority);
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.isBlank() || email.length() > 50) {
            return false;
        }
        int at = email.indexOf('@');
        int dot = email.lastIndexOf('.');
        return at > 0 && dot > at + 1 && dot < email.length() - 1;
    }
}