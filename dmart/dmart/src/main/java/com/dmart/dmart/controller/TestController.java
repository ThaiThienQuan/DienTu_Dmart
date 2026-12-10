package com.dmart.dmart.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dmart.dmart.repository.AccountRepository;
import com.dmart.dmart.repository.OrderDetailRepository;
import com.dmart.dmart.repository.OrderRepository;
import com.dmart.dmart.repository.ProductRepository;

@RestController
public class TestController {

    private final AccountRepository accountRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;

    public TestController(
            AccountRepository accountRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            OrderDetailRepository orderDetailRepository) {

        this.accountRepository = accountRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.orderDetailRepository = orderDetailRepository;
    }

    @GetMapping("/test-db")
    public Map<String, Long> testDatabase() {

        return Map.of(
            "accounts", accountRepository.count(),
            "products", productRepository.count(),
            "orders", orderRepository.count(),
            "orderDetails", orderDetailRepository.count()
        );
    }
}