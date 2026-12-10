package com.dmart.dmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.dmart.dmart.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, String> {
}
