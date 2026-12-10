package com.dmart.dmart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dmart.dmart.entity.OrderDetail;

@Repository
public interface OrderDetailRepository
        extends JpaRepository<OrderDetail, Long> {

    // Lay danh sach san pham theo ma don hang
    List<OrderDetail> findByOrderId(Long orderId);

}