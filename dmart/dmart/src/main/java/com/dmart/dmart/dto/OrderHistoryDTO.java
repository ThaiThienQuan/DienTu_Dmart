package com.dmart.dmart.dto;

import java.time.LocalDateTime;
import java.util.List;

public class OrderHistoryDTO {

    private Long id;
    private String username;
    private String phone;
    private String address;
    private String status = "RECORDED";
    private LocalDateTime createDate;
    private long total;
    private List<Item> items;

    public OrderHistoryDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDateTime getCreateDate() {
        return createDate;
    }

    public void setCreateDate(LocalDateTime createDate) {
        this.createDate = createDate;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public record Item(
            Integer productId,
            String productName,
            String image,
            Integer price,
            Integer quantity,
            long amount
            ) {

    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
