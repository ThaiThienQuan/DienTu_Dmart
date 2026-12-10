package com.dmart.dmart.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.dmart.dmart.entity.Authority;

public interface AuthorityRepository extends JpaRepository<Authority, Integer> {
    List<Authority> findByUsername(String username);
    boolean existsByUsername(String username);
}
