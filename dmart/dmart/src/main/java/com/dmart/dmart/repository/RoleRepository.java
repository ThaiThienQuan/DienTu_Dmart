package com.dmart.dmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.dmart.dmart.entity.Role;

public interface RoleRepository extends JpaRepository<Role, String> {
}
