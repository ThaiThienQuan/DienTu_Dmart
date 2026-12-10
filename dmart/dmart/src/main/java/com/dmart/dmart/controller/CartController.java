
package com.dmart.dmart.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.dmart.dmart.service.CartService;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // 1. Xem gio hang
    @GetMapping
    public Map<String, Object> viewCart() {

        return Map.of(
            "items", cartService.getItems(),
            "count", cartService.getCount(),
            "total", cartService.getAmount()
        );
    }

    // 2. Them san pham vao gio hang
    @PostMapping("/add/{id}")
    public Map<String, Object> add(
            @PathVariable("id") Integer id) {

        cartService.add(id);
        return viewCart();
    }

    // 3. Cap nhat so luong
    @PutMapping("/update/{id}")
    public Map<String, Object> update(
            @PathVariable("id") Integer id,
            @RequestParam("quantity") int quantity) {

        cartService.update(id, quantity);
        return viewCart();
    }

    // 4. Xoa mot san pham
    @DeleteMapping("/remove/{id}")
    public Map<String, Object> remove(
            @PathVariable("id") Integer id) {

        cartService.remove(id);
        return viewCart();
    }

    // 5. Xoa toan bo gio hang
    @DeleteMapping("/clear")
    public Map<String, Object> clear() {

        cartService.clear();
        return viewCart();
    }

    // 6. Xu ly du lieu khong hop le
    @ExceptionHandler(IllegalArgumentException.class)
    public void handleError(IllegalArgumentException ex) {

        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST, ex.getMessage());
    }
}
