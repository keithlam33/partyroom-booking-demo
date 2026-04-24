package com.woodenstudio.backend.booking.dto;

import java.time.LocalDateTime;

public record PaymentProofSummaryResponse(Long paymentProofId, Long bookingId, String publicReference,
    String fileUrl, String paymentReference, LocalDateTime submittedAt, LocalDateTime reviewedAt,
    String reviewNote) {
}