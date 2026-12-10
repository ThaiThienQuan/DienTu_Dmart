package com.dmart.dmart.dto;

public class CartItem {

    private Integer productId;
    private String name;
    private String image;
    private Integer price;
    private int quantity;

    public CartItem() {
    }

    public CartItem(Integer productId, String name,
                    String image, Integer price,
                    int quantity) {
        this.productId = productId;
        this.name = name;
        this.image = image;
        this.price = price;
        this.quantity = quantity;
    }

    public Integer getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public String getImage() {
        return image;
    }

    public Integer getPrice() {
        return price;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public long getAmount() {
        return (long) price * quantity;
    }
}