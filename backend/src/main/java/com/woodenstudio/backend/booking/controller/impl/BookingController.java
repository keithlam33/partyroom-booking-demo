package com.woodenstudio.backend.booking.controller.impl;

import com.woodenstudio.backend.auth.entity.User;
import com.woodenstudio.backend.booking.dto.BookingResponse;
import com.woodenstudio.backend.booking.controller.BookingOperation;
import com.woodenstudio.backend.booking.dto.BookingQuoteRequest;
import com.woodenstudio.backend.booking.dto.BookingQuoteResponse;
import com.woodenstudio.backend.booking.dto.CreateBookingRequest;
import com.woodenstudio.backend.booking.dto.PaymentProofUploadResponse;
import com.woodenstudio.backend.booking.service.BookingService;
import com.woodenstudio.backend.booking.service.PaymentProofService;
import com.woodenstudio.backend.common.response.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
public class BookingController implements BookingOperation {

  private final BookingService bookingService;
  private final PaymentProofService paymentProofService;

  @PostMapping("/api/bookings/quote")
  @Override
  public ApiResponse<BookingQuoteResponse> quoteBooking(@AuthenticationPrincipal User user,
      @Valid @RequestBody BookingQuoteRequest request) {
    return ApiResponse.success(this.bookingService.quoteBooking(request, user));
  }

  @PostMapping("/api/bookings")
  @Override
  public ApiResponse<BookingResponse> createBooking(@AuthenticationPrincipal User user,
      @Valid @RequestBody CreateBookingRequest request) {
    return ApiResponse.success(this.bookingService.createBooking(request, user),
        "Booking created. Upload payment proof before the deadline.");
  }

  @GetMapping("/api/bookings/reference/{publicReference}")
  @Override
  public ApiResponse<BookingResponse> getBookingByReference(@PathVariable String publicReference) {
    return ApiResponse.success(this.bookingService.getBookingByReference(publicReference));
  }

  @PatchMapping("/api/bookings/reference/{publicReference}/cancel")
  @Override
  public ApiResponse<BookingResponse> cancelBookingByReference(@PathVariable String publicReference) {
    return ApiResponse.success(this.bookingService.cancelBookingByReference(publicReference),
        "Booking cancelled.");
  }

  @PostMapping(value = "/api/bookings/reference/{publicReference}/payment-proof",
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @Override
  public ApiResponse<PaymentProofUploadResponse> uploadPaymentProof(@PathVariable String publicReference,
      @RequestPart("proof") MultipartFile proof,
      @RequestParam(value = "paymentReference", required = false) String paymentReference) {
    return ApiResponse.success(
        this.paymentProofService.upload(publicReference, proof, paymentReference),
        "Payment proof uploaded successfully.");
  }

  @GetMapping("/api/me/bookings")
  @Override
  public ApiResponse<List<BookingResponse>> getMyBookings(@AuthenticationPrincipal User user) {
    return ApiResponse.success(this.bookingService.getMyBookings(user));
  }

  @GetMapping("/api/me/bookings/{bookingId}")
  @Override
  public ApiResponse<BookingResponse> getMyBooking(@AuthenticationPrincipal User user,
      @PathVariable Long bookingId) {
    return ApiResponse.success(this.bookingService.getMyBooking(user, bookingId));
  }
}
