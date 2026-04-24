package com.woodenstudio.backend.booking.dto;

import java.time.LocalDateTime;

public record PaymentProofUploadResponse(String publicReference, String paymentReference,
    LocalDateTime submittedAt, String status) {
}
