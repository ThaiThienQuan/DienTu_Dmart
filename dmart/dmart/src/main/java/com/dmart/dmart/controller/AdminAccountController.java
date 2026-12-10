package com.dmart.dmart.controller;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import com.dmart.dmart.entity.Authority;
import com.dmart.dmart.entity.Role;
import com.dmart.dmart.repository.AccountRepository;
import com.dmart.dmart.repository.AuthorityRepository;
import com.dmart.dmart.repository.RoleRepository;

@RestController
@RequestMapping("/api/admin/accounts")
public class AdminAccountController {
    private final AccountRepository accounts;
    private final AuthorityRepository authorities;
    private final RoleRepository roles;

    public AdminAccountController(AccountRepository accounts, AuthorityRepository authorities,
            RoleRepository roles) {
        this.accounts = accounts;
        this.authorities = authorities;
        this.roles = roles;
    }

    @GetMapping
    public List<Map<String, Object>> list() {
        return accounts.findAll().stream().map(account -> Map.<String, Object>of(
                "username", account.getUsername(),
                "fullname", account.getFullname(),
                "email", account.getEmail(),
                "roles", authorities.findByUsername(account.getUsername()).stream()
                        .map(Authority::getRoleId).toList()))
                .toList();
    }

    @GetMapping("/roles")
    public List<Role> listRoles() {
        return roles.findAll();
    }

    @PutMapping("/{username}/role")
    @Transactional
    public Map<String, Object> updateRole(@PathVariable String username,
            @RequestBody RoleUpdate update) {
        if (!accounts.existsById(username) || update.roleId() == null
                || !roles.existsById(update.roleId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Tài khoản hoặc vai trò không hợp lệ");
        }
        authorities.deleteAll(authorities.findByUsername(username));
        Authority authority = new Authority();
        authority.setUsername(username);
        authority.setRoleId(update.roleId());
        authorities.save(authority);
        return Map.of("success", true);
    }

    public record RoleUpdate(String roleId) {}
}
