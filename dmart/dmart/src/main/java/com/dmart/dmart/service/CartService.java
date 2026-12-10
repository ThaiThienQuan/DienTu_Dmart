
package com.dmart.dmart.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import com.dmart.dmart.dto.CartItem;
import com.dmart.dmart.entity.Product;
import com.dmart.dmart.repository.ProductRepository;

@Service
@SessionScope
public class CartService {

    private final ProductRepository productRepository;

    private final Map<Integer, CartItem> cart =
            new LinkedHashMap<>();

    public CartService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // 1. Them san pham vao gio hang
    public synchronized void add(Integer productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                    new IllegalArgumentException("San pham khong ton tai"));

        if (!Boolean.TRUE.equals(product.getAvailable())) {
            throw new IllegalArgumentException(
                    "San pham khong con duoc ban");
        }

        CartItem item = cart.get(productId);

        if (item != null) {
            if (item.getQuantity() >= 999) {
                throw new IllegalArgumentException(
                        "Vuot qua so luong cho phep");
            }
            item.setQuantity(item.getQuantity() + 1);
        } else {
            item = new CartItem(
                    product.getId(),
                    product.getName(),
                    product.getImage(),
                    product.getPrice(),
                    1
            );

            cart.put(productId, item);
        }
    }

    // 2. Cap nhat so luong
    public synchronized void update(Integer productId, int quantity) {

        if (quantity < 1 || quantity > 999) {
            throw new IllegalArgumentException(
                    "So luong phai tu 1 den 999");
        }

        CartItem item = cart.get(productId);

        if (item == null) {
            throw new IllegalArgumentException(
                    "San pham khong co trong gio hang");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                    new IllegalArgumentException("San pham khong ton tai"));

        if (!Boolean.TRUE.equals(product.getAvailable())) {
            throw new IllegalArgumentException(
                    "San pham khong con duoc ban");
        }

        item.setQuantity(quantity);
    }

    // 3. Xoa san pham khoi gio hang
    public synchronized void remove(Integer productId) {
        cart.remove(productId);
    }

    // 4. Xoa toan bo gio hang
    public synchronized void clear() {
        cart.clear();
    }

    // 5. Lay danh sach san pham
    public synchronized Collection<CartItem> getItems() {
        for (Map.Entry<Integer, CartItem> entry : cart.entrySet()) {
            Product product = productRepository.findById(entry.getKey())
                    .orElseThrow(() ->
                        new IllegalArgumentException("San pham trong gio hang khong con ton tai"));
            if (!Boolean.TRUE.equals(product.getAvailable())) {
                throw new IllegalArgumentException(
                        "San pham " + product.getName() + " khong con duoc ban");
            }
            CartItem item = entry.getValue();
            item.setName(product.getName());
            item.setImage(product.getImage());
            item.setPrice(product.getPrice());
        }
        return new ArrayList<>(cart.values());
    }

    // 6. Tinh tong so luong san pham
    public synchronized int getCount() {
        return cart.values()
                .stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    // 7. Tinh tong tien gio hang
    public synchronized long getAmount() {
        return cart.values()
                .stream()
                .mapToLong(CartItem::getAmount)
                .sum();
    }

    // 8. Kiem tra gio hang rong
    public synchronized boolean isEmpty() {
        return cart.isEmpty();
    }
}
