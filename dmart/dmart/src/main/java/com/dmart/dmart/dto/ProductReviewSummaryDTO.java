package com.dmart.dmart.dto;

import java.util.List;

public record ProductReviewSummaryDTO(
    double averageRating,
    long totalReviews,
    List<CommentViewDTO> comments
) {}