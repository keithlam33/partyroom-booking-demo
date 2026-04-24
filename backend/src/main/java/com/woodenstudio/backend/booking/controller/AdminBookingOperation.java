package com.woodenstudio.backend.booking.controller;

import com.woodenstudio.backend.booking.dto.AdminBookingDecisionRequest;
import com.woodenstudio.backend.booking.dto.AdminCreateBookingRequest;
import com.woodenstudio.backend.booking.dto.BookingResponse;
import com.woodenstudio.backend.booking.dto.PaymentProofSummaryResponse;
import com.woodenstudio.backend.common.response.ApiResponse;
import java.util.List;

public interface AdminBookingOperation {

  ApiResponse<List<BookingResponse>> getAllBookings();

  ApiResponse<List<BookingResponse>> getPendingBookings();

  ApiResponse<List<BookingResponse>> getConfirmedBookings();

  ApiResponse<PaymentProofSummaryResponse> getLatestPaymentProof(Long bookingId);

  ApiResponse<BookingResponse> createAdminBooking(AdminCreateBookingRequest request);

  ApiResponse<BookingResponse> confirmBooking(Long bookingId, AdminBookingDecisionRequest request);

  ApiResponse<BookingResponse> cancelBooking(Long bookingId, AdminBookingDecisionRequest request);
}
