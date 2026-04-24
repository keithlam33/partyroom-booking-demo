package com.woodenstudio.backend.booking.service;

import com.woodenstudio.backend.booking.dto.PaymentProofSummaryResponse;
import com.woodenstudio.backend.booking.dto.PaymentProofUploadResponse;
import com.woodenstudio.backend.booking.entity.PaymentProof;
import com.woodenstudio.backend.booking.entity.Booking;
import org.springframework.web.multipart.MultipartFile;

public interface PaymentProofService {

  PaymentProofUploadResponse upload(String publicReference, MultipartFile proof,
      String paymentReference);

  void markLatestProofReviewed(Booking booking, String reviewNote);

  boolean hasPaymentProof(Long bookingId);

  PaymentProofSummaryResponse getLatestProofSummary(Long bookingId);

  PaymentProof getProofFile(Long paymentProofId);
}
