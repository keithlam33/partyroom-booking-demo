package com.woodenstudio.backend.booking.service;

import com.woodenstudio.backend.auth.entity.User;
import com.woodenstudio.backend.booking.dto.AdminBookingDecisionRequest;
import com.woodenstudio.backend.booking.dto.AdminCreateBookingRequest;
import com.woodenstudio.backend.booking.dto.BookingResponse;
import com.woodenstudio.backend.booking.dto.BookingQuoteRequest;
import com.woodenstudio.backend.booking.dto.BookingQuoteResponse;
import com.woodenstudio.backend.booking.dto.CreateBookingRequest;
import java.util.List;

public interface BookingService {

  BookingQuoteResponse quoteBooking(BookingQuoteRequest request, User user);

  BookingResponse createBooking(CreateBookingRequest request, User user);

  BookingResponse createAdminBooking(AdminCreateBookingRequest request);

  BookingResponse getBookingByReference(String publicReference);

  BookingResponse cancelBookingByReference(String publicReference);

  List<BookingResponse> getMyBookings(User user);

  BookingResponse getMyBooking(User user, Long bookingId);

  List<BookingResponse> getPendingBookings();

  List<BookingResponse> getAllBookings();

  List<BookingResponse> getConfirmedBookings();

  BookingResponse confirmBooking(Long bookingId, AdminBookingDecisionRequest request);

  BookingResponse cancelBooking(Long bookingId, AdminBookingDecisionRequest request);

  void expireOverdueBookings();
}
