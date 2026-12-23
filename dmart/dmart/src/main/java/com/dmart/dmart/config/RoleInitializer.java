package com.dmart.dmart.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.dmart.dmart.entity.Role;
import com.dmart.dmart.repository.RoleRepository;

@Component
public class RoleInitializer implements CommandLineRunner {
    private final RoleRepository roles;

    public RoleInitializer(RoleRepository roles) {
        this.roles = roles;
    }

    @Override
    public void run(String... args) {
        ensureRole("ADMIN", "Quản trị viên");
        if (!roles.existsById("STAFF") && !roles.existsById("STAF")) {
            ensureRole("STAFF", "Nhân viên");
        }
        ensureRole("CUST", "Khách hàng");
    }

    private void ensureRole(String id, String name) {
        if (!roles.existsById(id)) {
            Role role = new Role();
            role.setId(id);
            role.setName(name);
            roles.save(role);
        }
    }
}