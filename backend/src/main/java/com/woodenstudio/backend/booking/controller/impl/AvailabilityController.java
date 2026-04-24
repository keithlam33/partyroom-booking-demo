package com.woodenstudio.backend.booking.controller.impl;

import com.woodenstudio.backend.booking.controller.AvailabilityOperation;
import com.woodenstudio.backend.booking.dto.AvailabilityResponse;
import com.woodenstudio.backend.booking.service.AvailabilityService;
import com.woodenstudio.backend.common.response.ApiResponse;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/availability")
@RequiredArgsConstructor
public class AvailabilityController implements AvailabilityOperation {

  private final AvailabilityService availabilityService;

  @GetMapping
  @Override
  public ApiResponse<AvailabilityResponse> getAvailability(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
    return ApiResponse.success(this.availabilityService.getAvailability(date));
  }
}
