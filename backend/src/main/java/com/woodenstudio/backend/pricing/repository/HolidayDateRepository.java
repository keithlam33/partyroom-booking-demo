package com.woodenstudio.backend.pricing.repository;

import com.woodenstudio.backend.pricing.entity.HolidayDate;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HolidayDateRepository extends JpaRepository<HolidayDate, Long> {

  boolean existsByHolidayDateAndActiveTrue(LocalDate holidayDate);

  Optional<HolidayDate> findByHolidayDate(LocalDate holidayDate);

  List<HolidayDate> findAllByActiveTrueOrderByHolidayDateAsc();
}
