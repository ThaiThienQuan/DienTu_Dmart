package com.dmart.dmart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dmart.dmart.entity.Order;

@Repository
public interface OrderRepository
        extends JpaRepository<Order, Long> {

    // Lay lich su mua hang cua khach hang
    List<Order> findByUsernameOrderByCreateDateDesc(
            String username);

    // Lay danh sach tat ca don hang
    List<Order> findAllByOrderByCreateDateDesc();

    java.util.Optional<Order> findFirstByUsernameOrderByCreateDateDesc(String username);
}