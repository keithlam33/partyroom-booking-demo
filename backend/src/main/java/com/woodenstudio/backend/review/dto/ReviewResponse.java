package com.woodenstudio.backend.review.dto;

import java.time.LocalDateTime;

public record ReviewResponse(Long id, Integer rating, String comment, LocalDateTime createdAt,
    String customerName) {
}
