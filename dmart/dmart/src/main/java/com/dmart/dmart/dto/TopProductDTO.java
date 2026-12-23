package com.dmart.dmart.dto;

public record TopProductDTO(
    int id,
    String name,
    String image,
    int price,
    long totalSold,
    long totalRevenue
) {}