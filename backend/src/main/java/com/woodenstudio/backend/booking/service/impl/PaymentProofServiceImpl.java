package com.woodenstudio.backend.booking.service.impl;

import com.woodenstudio.backend.booking.dto.PaymentProofSummaryResponse;
import com.woodenstudio.backend.booking.dto.PaymentProofUploadResponse;
import com.woodenstudio.backend.booking.entity.Booking;
import com.woodenstudio.backend.booking.entity.BookingStatus;
import com.woodenstudio.backend.booking.entity.PaymentProof;
import com.woodenstudio.backend.booking.repository.BookingRepository;
import com.woodenstudio.backend.booking.repository.PaymentProofRepository;
import com.woodenstudio.backend.booking.service.PaymentProofService;
import com.woodenstudio.backend.common.exception.BusinessException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class PaymentProofServiceImpl implements PaymentProofService {

  private final BookingRepository bookingRepository;
  private final PaymentProofRepository paymentProofRepository;

  @Value("${app.payment-proof-dir}")
  private String paymentProofDir;

  @Override
  @Transactional
  public PaymentProofUploadResponse upload(String publicReference, MultipartFile proof,
      String paymentReference) {
    if (proof == null || proof.isEmpty()) {
      throw new BusinessException(HttpStatus.BAD_REQUEST, "Payment proof file is required.");
    }

    Booking booking = this.bookingRepository.findByPublicReference(publicReference)
        .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Booking not found."));

    if (booking.getStatus() != BookingStatus.PENDING_REVIEW) {
      throw new BusinessException(HttpStatus.BAD_REQUEST,
          "Payment proof can only be uploaded for pending bookings.");
    }

    String filePath = storeFile(proof, publicReference);
    PaymentProof paymentProof = this.paymentProofRepository.save(PaymentProof.builder()
        .booking(booking)
        .fileUrl(filePath)
        .paymentReference(normalizePaymentReference(paymentReference))
        .build());

    booking.setPaymentDeadline(null);

    return new PaymentProofUploadResponse(publicReference, paymentProof.getPaymentReference(),
        paymentProof.getSubmittedAt(), booking.getStatus().name());
  }

  @Override
  public void markLatestProofReviewed(Booking booking, String reviewNote) {
    this.paymentProofRepository.findTopByBookingIdOrderBySubmittedAtDesc(booking.getId())
        .ifPresent(proof -> {
          proof.setReviewedAt(LocalDateTime.now());
          proof.setReviewNote(reviewNote);
        });
  }

  @Override
  public boolean hasPaymentProof(Long bookingId) {
    return this.paymentProofRepository.findTopByBookingIdOrderBySubmittedAtDesc(bookingId).isPresent();
  }

  @Override
  @Transactional(readOnly = true)
  public PaymentProofSummaryResponse getLatestProofSummary(Long bookingId) {
    PaymentProof proof = this.paymentProofRepository.findTopByBookingIdOrderBySubmittedAtDesc(bookingId)
        .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Payment proof not found."));
    Booking booking = proof.getBooking();
    return new PaymentProofSummaryResponse(proof.getId(), booking.getId(), booking.getPublicReference(),
        proof.getFileUrl(), proof.getPaymentReference(), proof.getSubmittedAt(), proof.getReviewedAt(),
        proof.getReviewNote());
  }

  @Override
  @Transactional(readOnly = true)
  public PaymentProof getProofFile(Long paymentProofId) {
    return this.paymentProofRepository.findById(paymentProofId)
        .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Payment proof not found."));
  }

  private String normalizePaymentReference(String paymentReference) {
    if (paymentReference == null) {
      return null;
    }
    String normalized = paymentReference.trim();
    return normalized.isEmpty() ? null : normalized;
  }

  private String storeFile(MultipartFile proof, String publicReference) {
    try {
      Path baseDir = Paths.get(this.paymentProofDir);
      Files.createDirectories(baseDir);
      String originalName = proof.getOriginalFilename() == null ? "proof" : proof.getOriginalFilename();
      String safeName = UUID.randomUUID() + "-" + originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
      Path target = baseDir.resolve(publicReference + "-" + safeName);
      proof.transferTo(target);
      return target.toString();
    } catch (IOException e) {
      throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR,
          "Failed to store payment proof.");
    }
  }
}
