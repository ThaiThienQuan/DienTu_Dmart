package com.dmart.dmart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dmart.dmart.entity.Product;

public interface ProductRepository
        extends JpaRepository<Product, Integer> {

    List<Product> findByAvailableTrue();

}