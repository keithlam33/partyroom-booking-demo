package com.woodenstudio.backend.booking.service;

import com.woodenstudio.backend.booking.dto.AvailabilityResponse;
import java.time.LocalDate;

public interface AvailabilityService {

  AvailabilityResponse getAvailability(LocalDate date);
}
