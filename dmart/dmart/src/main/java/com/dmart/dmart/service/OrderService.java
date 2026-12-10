package com.dmart.dmart.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.dmart.dmart.dto.CartItem;
import com.dmart.dmart.dto.CheckoutRequest;
import com.dmart.dmart.dto.OrderHistoryDTO;
import com.dmart.dmart.entity.Order;
import com.dmart.dmart.entity.OrderDetail;
import com.dmart.dmart.entity.Product;
import com.dmart.dmart.repository.AccountRepository;
import com.dmart.dmart.repository.OrderDetailRepository;
import com.dmart.dmart.repository.OrderRepository;
import com.dmart.dmart.repository.ProductRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final AccountRepository accountRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;

    public OrderService(
            OrderRepository orderRepository,
            OrderDetailRepository orderDetailRepository,
            AccountRepository accountRepository,
            ProductRepository productRepository,
            CartService cartService) {

        this.orderRepository = orderRepository;
        this.orderDetailRepository = orderDetailRepository;
        this.accountRepository = accountRepository;
        this.productRepository = productRepository;
        this.cartService = cartService;
    }

    @Transactional
    public Map<String, Object> checkout(CheckoutRequest request) {

        // 1. Kiem tra gio hang
        if (cartService.isEmpty()) {
            throw new IllegalArgumentException(
                    "Gio hang dang trong");
        }

        String username = request.getUsername();

        if (username == null || username.isBlank()
                || !accountRepository.existsById(username)) {
            throw new IllegalArgumentException(
                    "Tai khoan khong ton tai");
        }

        // 3. Kiem tra so dien thoai
        String phone = request.getPhone();

        if (phone == null || !phone.matches("[0-9]{10}")) {
            throw new IllegalArgumentException(
                    "So dien thoai phai gom 10 chu so");
        }

        // 4. Kiem tra dia chi
        String address = request.getAddress();

        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException(
                    "Vui long nhap dia chi giao hang");
        }

        address = address.trim();

        if (address.length() > 100) {
            throw new IllegalArgumentException(
                    "Dia chi khong duoc qua 100 ky tu");
        }

        Collection<CartItem> items = cartService.getItems();

        // 5. Tao don hang
        Order order = new Order();
        order.setUsername(username);
        order.setPhone(phone);
        order.setAddress(address);
        order.setCreateDate(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);

        long total = 0;
        int totalQuantity = 0;

        // 6. Luu chi tiet don hang
        for (CartItem item : items) {

            Product product = productRepository
                    .findById(item.getProductId())
                    .orElseThrow(()
                            -> new IllegalArgumentException(
                                    "San pham khong ton tai"));

            if (!Boolean.TRUE.equals(product.getAvailable())) {
                throw new IllegalArgumentException(
                        "San pham khong con duoc ban");
            }

            int quantity = item.getQuantity();

            if (quantity < 1 || quantity > 999) {
                throw new IllegalArgumentException(
                        "So luong khong hop le");
            }

            if (product.getPrice() == null
                    || product.getPrice() < 0) {
                throw new IllegalArgumentException(
                        "Gia san pham khong hop le");
            }

            OrderDetail detail = new OrderDetail();

            detail.setOrderId(savedOrder.getId());
            detail.setProductId(product.getId());
            detail.setPrice(product.getPrice());
            detail.setQuantity(quantity);

            orderDetailRepository.save(detail);

            total += (long) product.getPrice() * quantity;
            totalQuantity += quantity;
        }

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        cartService.clear();
                    }
                });

        // 8. Tra ve ket qua
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("success", true);
        result.put("message", "Dat hang thanh cong");
        result.put("orderId", savedOrder.getId());
        result.put("username", username);
        result.put("phone", phone);
        result.put("address", address);
        result.put("quantity", totalQuantity);
        result.put("total", total);

        return result;
    }
    // Lay lich su mua hang theo tai khoan

    public List<OrderHistoryDTO> getOrderHistory(String username) {

        return orderRepository
                .findByUsernameOrderByCreateDateDesc(username)
                .stream()
                .map(this::convertToHistoryDTO)
                .toList();
    }

// Lay tat ca don hang
    public List<OrderHistoryDTO> getAllOrders() {

        return orderRepository
                .findAllByOrderByCreateDateDesc()
                .stream()
                .map(this::convertToHistoryDTO)
                .toList();
    }

// Chuyen doi Order thanh OrderHistoryDTO
    private OrderHistoryDTO convertToHistoryDTO(Order order) {

        OrderHistoryDTO dto = new OrderHistoryDTO();

        dto.setId(order.getId());
        dto.setUsername(order.getUsername());
        dto.setPhone(order.getPhone());
        dto.setAddress(order.getAddress());
        dto.setStatus("RECORDED");
        dto.setCreateDate(order.getCreateDate());

        List<OrderDetail> details
                = orderDetailRepository.findByOrderId(order.getId());

        List<OrderHistoryDTO.Item> items = new ArrayList<>();

        long total = 0;

        for (OrderDetail detail : details) {

            Product product = productRepository
                    .findById(detail.getProductId())
                    .orElse(null);

            String productName = product != null
                    ? product.getName()
                    : "San pham khong con ton tai";

            String image = product != null
                    ? product.getImage()
                    : "";

            long amount
                    = (long) detail.getPrice() * detail.getQuantity();

            items.add(new OrderHistoryDTO.Item(
                    detail.getProductId(),
                    productName,
                    image,
                    detail.getPrice(),
                    detail.getQuantity(),
                    amount
            ));

            total += amount;
        }

        dto.setItems(items);
        dto.setTotal(total);

        return dto;
    }
// Lay chi tiet don hang theo ID

    public OrderHistoryDTO getOrderById(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(()
                        -> new IllegalArgumentException(
                                "Don hang khong ton tai"));

        return convertToHistoryDTO(order);
    }

}
