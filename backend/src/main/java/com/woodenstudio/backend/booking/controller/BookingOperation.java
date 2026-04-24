package com.woodenstudio.backend.booking.controller;

import com.woodenstudio.backend.auth.entity.User;
import com.woodenstudio.backend.booking.dto.BookingResponse;
import com.woodenstudio.backend.booking.dto.BookingQuoteRequest;
import com.woodenstudio.backend.booking.dto.BookingQuoteResponse;
import com.woodenstudio.backend.booking.dto.CreateBookingRequest;
import com.woodenstudio.backend.booking.dto.PaymentProofUploadResponse;
import com.woodenstudio.backend.common.response.ApiResponse;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface BookingOperation {

  ApiResponse<BookingQuoteResponse> quoteBooking(User user, BookingQuoteRequest request);

  ApiResponse<BookingResponse> createBooking(User user, CreateBookingRequest request);

  ApiResponse<BookingResponse> getBookingByReference(String publicReference);

  ApiResponse<BookingResponse> cancelBookingByReference(String publicReference);

  ApiResponse<PaymentProofUploadResponse> uploadPaymentProof(String publicReference,
      MultipartFile proof, String paymentReference);

  ApiResponse<List<BookingResponse>> getMyBookings(User user);

  ApiResponse<BookingResponse> getMyBooking(User user, Long bookingId);
}
