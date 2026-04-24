package com.woodenstudio.backend.pricing.repository;

import com.woodenstudio.backend.pricing.entity.GuestTier;
import com.woodenstudio.backend.pricing.entity.PricingDayType;
import com.woodenstudio.backend.pricing.entity.PricingRule;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PricingRuleRepository extends JpaRepository<PricingRule, Long> {

  boolean existsByActiveTrue();

  List<PricingRule> findAllByActiveTrueOrderByGuestTierAscPricingDayTypeAscWindowStartAscDurationHoursAsc();

  List<PricingRule> findAllByActiveTrueAndGuestTierAndPricingDayTypeOrderByWindowStartAscDurationHoursAsc(
      GuestTier guestTier, PricingDayType pricingDayType);
}
