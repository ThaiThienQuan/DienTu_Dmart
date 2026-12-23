package com.dmart.dmart.dto;

import java.time.LocalDateTime;

public record CommentViewDTO(
    Integer id,
    String username,
    String fullname,
    Integer productId,
    String productName,
    Integer rating,
    String contents,
    LocalDateTime date,
    Boolean status
) {}