package com.woodenstudio.backend.booking.service.impl;

import com.woodenstudio.backend.booking.dto.AvailabilityResponse;
import com.woodenstudio.backend.booking.entity.BookingStatus;
import com.woodenstudio.backend.booking.repository.BookingBlockRepository;
import com.woodenstudio.backend.booking.service.AvailabilityService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AvailabilityServiceImpl implements AvailabilityService {

  private static final List<BookingStatus> ACTIVE_STATUSES =
      List.of(BookingStatus.PENDING_REVIEW, BookingStatus.CONFIRMED);

  private final BookingBlockRepository bookingBlockRepository;

  @Value("${app.slot-minutes}")
  private Integer slotMinutes;

  @Value("${app.max-booking-hours}")
  private Integer maxBookingHours;

  @Override
  public AvailabilityResponse getAvailability(LocalDate date) {
    LocalDateTime start = date.atStartOfDay();
    LocalDateTime end = date.plusDays(1).atStartOfDay().plusHours(this.maxBookingHours);
    List<LocalDateTime> blockedSlots =
        this.bookingBlockRepository.findBlockedSlots(start, end, ACTIVE_STATUSES);
    List<LocalDateTime> pendingSlots =
        this.bookingBlockRepository.findBlockedSlotsByStatus(start, end, BookingStatus.PENDING_REVIEW);
    List<LocalDateTime> confirmedSlots =
        this.bookingBlockRepository.findBlockedSlotsByStatus(start, end, BookingStatus.CONFIRMED);

    return new AvailabilityResponse(date, this.slotMinutes, LocalTime.MIDNIGHT,
        LocalTime.of(23, 30), true, blockedSlots, pendingSlots, confirmedSlots);
  }
}
