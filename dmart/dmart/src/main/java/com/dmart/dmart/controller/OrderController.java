package com.dmart.dmart.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.security.Principal;

import com.dmart.dmart.dto.CheckoutRequest;
import com.dmart.dmart.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // 1. Tao don hang
    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(
            @RequestBody CheckoutRequest request, Principal principal) {

        try {
            request.setUsername(principal.getName());
            return ResponseEntity.ok(
                    orderService.checkout(request));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(
                    Map.of(
                            "success", false,
                            "message", e.getMessage()
                    )
            );
        }
    }

    // 2. Lay lich su mua hang - dung de kiem thu
    @GetMapping("/history")
    public ResponseEntity<?> getOrderHistory(Principal principal) {
        return ResponseEntity.ok(
                orderService.getOrderHistory(principal.getName())
        );
    }
    // 3. Lay tat ca don hang - chi danh cho Admin

    @GetMapping("/admin/all")
    public ResponseEntity<?> getAllOrders(
            jakarta.servlet.http.HttpServletRequest request) {

        if (request.getUserPrincipal() == null) {
            return ResponseEntity.status(401).body(
                    Map.of(
                            "success", false,
                            "message", "Vui long dang nhap"
                    )
            );
        }

        if (!request.isUserInRole("ADMIN") && !request.isUserInRole("STAFF")) {
            return ResponseEntity.status(403).body(
                    Map.of(
                            "success", false,
                            "message", "Khong co quyen truy cap"
                    )
            );
        }

        return ResponseEntity.ok(
                orderService.getAllOrders()
        );
    }
// 4. Xem chi tiet don hang - chi danh cho Admin

    @GetMapping("/admin/{id}")
    public ResponseEntity<?> getOrderDetail(
            @PathVariable Long id,
            jakarta.servlet.http.HttpServletRequest request) {

        if (request.getUserPrincipal() == null) {
            return ResponseEntity.status(401).body(
                    Map.of(
                            "success", false,
                            "message", "Vui long dang nhap"
                    )
            );
        }

        if (!request.isUserInRole("ADMIN") && !request.isUserInRole("STAFF")) {
            return ResponseEntity.status(403).body(
                    Map.of(
                            "success", false,
                            "message", "Khong co quyen truy cap"
                    )
            );
        }

        try {
            return ResponseEntity.ok(
                    orderService.getOrderById(id)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(
                    Map.of(
                            "success", false,
                            "message", e.getMessage()
                    )
            );
        }
    }

}
