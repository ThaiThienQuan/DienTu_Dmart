package com.dmart.dmart.dto;

import java.util.List;

public record DashboardSummaryDTO(
    long totalRevenue,
    long totalOrders,
    long totalProducts,
    long totalComments,
    List<Integer> availableYears
) {}