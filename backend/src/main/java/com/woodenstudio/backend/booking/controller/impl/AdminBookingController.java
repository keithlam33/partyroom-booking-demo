package com.woodenstudio.backend.booking.controller.impl;

import com.woodenstudio.backend.booking.controller.AdminBookingOperation;
import com.woodenstudio.backend.booking.dto.AdminBookingDecisionRequest;
import com.woodenstudio.backend.booking.dto.AdminCreateBookingRequest;
import com.woodenstudio.backend.booking.dto.BookingResponse;
import com.woodenstudio.backend.booking.dto.PaymentProofSummaryResponse;
import com.woodenstudio.backend.booking.entity.PaymentProof;
import com.woodenstudio.backend.booking.service.BookingService;
import com.woodenstudio.backend.booking.service.PaymentProofService;
import com.woodenstudio.backend.common.exception.BusinessException;
import com.woodenstudio.backend.common.response.ApiResponse;
import jakarta.validation.Valid;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/bookings")
@RequiredArgsConstructor
public class AdminBookingController implements AdminBookingOperation {

  private final BookingService bookingService;
  private final PaymentProofService paymentProofService;

  @GetMapping
  @Override
  public ApiResponse<List<BookingResponse>> getAllBookings() {
    return ApiResponse.success(this.bookingService.getAllBookings());
  }

  @GetMapping("/pending")
  @Override
  public ApiResponse<List<BookingResponse>> getPendingBookings() {
    return ApiResponse.success(this.bookingService.getPendingBookings());
  }

  @GetMapping("/confirmed")
  @Override
  public ApiResponse<List<BookingResponse>> getConfirmedBookings() {
    return ApiResponse.success(this.bookingService.getConfirmedBookings());
  }

  @GetMapping("/{bookingId}/payment-proof")
  @Override
  public ApiResponse<PaymentProofSummaryResponse> getLatestPaymentProof(@PathVariable Long bookingId) {
    return ApiResponse.success(this.paymentProofService.getLatestProofSummary(bookingId));
  }

  @GetMapping("/payment-proofs/{paymentProofId}/file")
  public ResponseEntity<Resource> getPaymentProofFile(@PathVariable Long paymentProofId) {
    PaymentProof proof = this.paymentProofService.getProofFile(paymentProofId);
    Path proofPath = Path.of(proof.getFileUrl()).normalize();

    if (!Files.exists(proofPath) || !Files.isRegularFile(proofPath)) {
      throw new BusinessException(HttpStatus.NOT_FOUND, "Payment proof file not found.");
    }

    try {
      Resource resource = new UrlResource(proofPath.toUri());
      String contentType = Files.probeContentType(proofPath);
      MediaType mediaType = contentType == null
          ? MediaType.APPLICATION_OCTET_STREAM
          : MediaType.parseMediaType(contentType);

      return ResponseEntity.ok()
          .contentType(mediaType)
          .header(HttpHeaders.CONTENT_DISPOSITION,
              "inline; filename=\"" + proofPath.getFileName().toString() + "\"")
          .body(resource);
    } catch (MalformedURLException e) {
      throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR,
          "Failed to read payment proof file.");
    } catch (java.io.IOException e) {
      throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR,
          "Failed to detect payment proof file type.");
    }
  }

  @PostMapping
  @Override
  public ApiResponse<BookingResponse> createAdminBooking(
      @Valid @RequestBody AdminCreateBookingRequest request) {
    return ApiResponse.success(this.bookingService.createAdminBooking(request),
        "Admin booking created.");
  }

  @PatchMapping("/{bookingId}/confirm")
  @Override
  public ApiResponse<BookingResponse> confirmBooking(@PathVariable Long bookingId,
      @RequestBody(required = false) AdminBookingDecisionRequest request) {
    AdminBookingDecisionRequest safeRequest =
        request == null ? new AdminBookingDecisionRequest(null) : request;
    return ApiResponse.success(this.bookingService.confirmBooking(bookingId, safeRequest),
        "Booking confirmed.");
  }

  @PatchMapping("/{bookingId}/cancel")
  @Override
  public ApiResponse<BookingResponse> cancelBooking(@PathVariable Long bookingId,
      @RequestBody(required = false) AdminBookingDecisionRequest request) {
    AdminBookingDecisionRequest safeRequest =
        request == null ? new AdminBookingDecisionRequest(null) : request;
    return ApiResponse.success(this.bookingService.cancelBooking(bookingId, safeRequest),
        "Booking cancelled.");
  }
}
