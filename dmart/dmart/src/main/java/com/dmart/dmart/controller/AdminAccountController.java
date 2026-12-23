package com.dmart.dmart.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dmart.dmart.entity.Role;
import com.dmart.dmart.service.AccountService;
import com.dmart.dmart.service.AccountService.AccountResponse;

@RestController
@RequestMapping("/api/admin/accounts")
public class AdminAccountController {
    private final AccountService accountService;

    public AdminAccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public List<AccountResponse> list() {
        return accountService.listAllAccounts();
    }

    @GetMapping("/roles")
    public List<Role> listRoles() {
        return accountService.listAllRoles();
    }

    @PostMapping("/staff")
    public ResponseEntity<AccountResponse> createStaff(@RequestBody CreateStaffRequest req) {
        AccountResponse created = accountService.createStaff(
                req.username(), req.fullname(), req.email(), req.password(), req.roleId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{username}/role")
    public Map<String, Object> updateRole(@PathVariable String username,
            @RequestBody RoleUpdate update,
            Authentication authentication) {
        accountService.updateAccountRole(username, update.roleId(), authentication.getName());
        return Map.of("success", true);
    }

    public record RoleUpdate(String roleId) {}

    public record CreateStaffRequest(
            String username, String fullname, String email, String password, String roleId) {}
}