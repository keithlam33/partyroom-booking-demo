package com.woodenstudio.backend.booking.controller;

import com.woodenstudio.backend.booking.dto.AvailabilityResponse;
import com.woodenstudio.backend.common.response.ApiResponse;
import java.time.LocalDate;

public interface AvailabilityOperation {

  ApiResponse<AvailabilityResponse> getAvailability(LocalDate date);
}
