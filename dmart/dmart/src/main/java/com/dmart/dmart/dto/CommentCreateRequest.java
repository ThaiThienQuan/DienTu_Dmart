package com.dmart.dmart.dto;

public record CommentCreateRequest(
    Integer productId,
    Integer rating,
    String contents
) {}