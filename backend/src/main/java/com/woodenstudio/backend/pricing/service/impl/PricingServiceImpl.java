package com.woodenstudio.backend.pricing.service.impl;

import com.woodenstudio.backend.common.exception.BusinessException;
import com.woodenstudio.backend.pricing.dto.CouponResponse;
import com.woodenstudio.backend.pricing.dto.CreateCouponRequest;
import com.woodenstudio.backend.pricing.dto.CreatePromotionRequest;
import com.woodenstudio.backend.pricing.dto.HolidayDateResponse;
import com.woodenstudio.backend.pricing.dto.PricingCatalogResponse;
import com.woodenstudio.backend.pricing.dto.PricingPackageResponse;
import com.woodenstudio.backend.pricing.dto.PricingQuoteDetails;
import com.woodenstudio.backend.pricing.dto.PromotionResponse;
import com.woodenstudio.backend.pricing.dto.UpdateActiveStatusRequest;
import com.woodenstudio.backend.pricing.dto.UpsertHolidayDateRequest;
import com.woodenstudio.backend.pricing.entity.Coupon;
import com.woodenstudio.backend.pricing.entity.DiscountType;
import com.woodenstudio.backend.pricing.entity.GuestTier;
import com.woodenstudio.backend.pricing.entity.HolidayDate;
import com.woodenstudio.backend.pricing.entity.PricingDayType;
import com.woodenstudio.backend.pricing.entity.PricingRule;
import com.woodenstudio.backend.pricing.entity.PromotionCampaign;
import com.woodenstudio.backend.pricing.repository.CouponRepository;
import com.woodenstudio.backend.pricing.repository.HolidayDateRepository;
import com.woodenstudio.backend.pricing.repository.PricingRuleRepository;
import com.woodenstudio.backend.pricing.repository.PromotionCampaignRepository;
import com.woodenstudio.backend.pricing.service.PricingAdminService;
import com.woodenstudio.backend.pricing.service.PricingService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PricingServiceImpl implements PricingService, PricingAdminService {

  private static final BigDecimal EXTRA_HOUR_CHARGE_PER_PERSON = new BigDecimal("35.00");
  private static final LocalTime MIDNIGHT_SESSION_START = LocalTime.MIDNIGHT;
  private static final LocalTime MIDNIGHT_SESSION_END = LocalTime.of(8, 0);

  private final PricingRuleRepository pricingRuleRepository;
  private final HolidayDateRepository holidayDateRepository;
  private final PromotionCampaignRepository promotionCampaignRepository;
  private final CouponRepository couponRepository;

  @Value("${app.max-booking-hours}")
  private Integer maxBookingHours;

  @Override
  @Transactional(readOnly = true)
  public PricingCatalogResponse getPricingCatalog(LocalDate date, Integer numberOfPeople,
      String couponCode) {
    GuestTier guestTier = GuestTier.fromNumberOfPeople(numberOfPeople);
    PricingDayType pricingDayType = resolvePricingDayType(date);
    String normalizedCouponCode = normalizeCouponCode(couponCode);

    List<PricingRule> rules = this.pricingRuleRepository
        .findAllByActiveTrueAndGuestTierAndPricingDayTypeOrderByWindowStartAscDurationHoursAsc(
            guestTier, pricingDayType);
    List<PricingPackageResponse> packages = buildCatalogPackages(rules, date, numberOfPeople,
        pricingDayType, normalizedCouponCode);

    return new PricingCatalogResponse(date, formatDateLabel(date), pricingDayType.name(),
        guestTier.name(), numberOfPeople, packages);
  }

  @Override
  @Transactional(readOnly = true)
  public PricingQuoteDetails calculatePricing(LocalDateTime startTime, LocalDateTime endTime,
      Integer numberOfPeople, String couponCode) {
    long totalMinutes = Duration.between(startTime, endTime).toMinutes();
    if (totalMinutes <= 0 || totalMinutes % 60 != 0) {
      throw new BusinessException(HttpStatus.BAD_REQUEST,
          "No matching price is available for the selected booking duration.");
    }

    GuestTier guestTier = GuestTier.fromNumberOfPeople(numberOfPeople);
    PricingDayType pricingDayType = resolvePricingDayType(startTime.toLocalDate());
    Integer durationHours = Math.toIntExact(totalMinutes / 60);
    List<PricingRule> rules = this.pricingRuleRepository
        .findAllByActiveTrueAndGuestTierAndPricingDayTypeOrderByWindowStartAscDurationHoursAsc(
            guestTier, pricingDayType);

    PricingRule exactRule = rules.stream()
        .filter(candidate -> candidate.getDurationHours().equals(durationHours))
        .filter(candidate -> matchesWindow(candidate, startTime))
        .findFirst()
        .orElse(null);
    if (exactRule != null) {
      return calculateForRule(exactRule, durationHours, startTime.toLocalDate(), numberOfPeople,
          pricingDayType, couponCode);
    }

    PricingRule extendableRule = rules.stream()
        .filter(this::isExtendableWindow)
        .filter(candidate -> matchesWindow(candidate, startTime))
        .filter(candidate -> candidate.getDurationHours() < durationHours)
        .max(Comparator.comparing(PricingRule::getDurationHours))
        .orElse(null);
    if (extendableRule != null) {
      return calculateForRule(extendableRule, durationHours, startTime.toLocalDate(),
          numberOfPeople, pricingDayType, couponCode);
    }

    throw new BusinessException(HttpStatus.BAD_REQUEST,
        "No price is configured for this date, time, guest count, and duration.");
  }

  @Override
  @Transactional(readOnly = true)
  public boolean isHolidayPricingDate(LocalDate date) {
    return resolvePricingDayType(date) == PricingDayType.HOLIDAY;
  }

  @Override
  @Transactional
  public void markCouponUsed(String couponCode) {
    String normalizedCouponCode = normalizeCouponCode(couponCode);
    if (normalizedCouponCode == null) {
      return;
    }

    Coupon coupon = this.couponRepository.findByCodeIgnoreCase(normalizedCouponCode)
        .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Coupon not found."));
    coupon.setUsedCount(coupon.getUsedCount() + 1);
  }

  @Override
  @Transactional(readOnly = true)
  public List<HolidayDateResponse> getHolidayDates() {
    return this.holidayDateRepository.findAllByActiveTrueOrderByHolidayDateAsc().stream()
        .map(this::toResponse).toList();
  }

  @Override
  @Transactional
  public HolidayDateResponse upsertHolidayDate(UpsertHolidayDateRequest request) {
    HolidayDate holidayDate = this.holidayDateRepository.findByHolidayDate(request.date())
        .orElse(HolidayDate.builder().holidayDate(request.date()).build());
    holidayDate.setNote(request.note());
    holidayDate.setActive(true);
    return toResponse(this.holidayDateRepository.save(holidayDate));
  }

  @Override
  @Transactional
  public void removeHolidayDate(LocalDate date) {
    HolidayDate holidayDate = this.holidayDateRepository.findByHolidayDate(date)
        .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Holiday date not found."));
    holidayDate.setActive(false);
  }

  @Override
  @Transactional(readOnly = true)
  public List<PromotionResponse> getPromotions() {
    return this.promotionCampaignRepository.findAllByOrderByCreatedAtDesc().stream()
        .map(this::toResponse).toList();
  }

  @Override
  @Transactional
  public PromotionResponse createPromotion(CreatePromotionRequest request) {
    validateDiscountWindow(request.startDate(), request.endDate());
    validateDiscountValue(request.discountType(), request.discountValue());

    PromotionCampaign promotion = this.promotionCampaignRepository.save(PromotionCampaign.builder()
        .name(request.name()).description(request.description())
        .discountType(request.discountType()).discountValue(request.discountValue())
        .startDate(request.startDate()).endDate(request.endDate()).guestTier(request.guestTier())
        .minPeople(request.minPeople()).minDurationHours(request.minDurationHours())
        .pricingDayType(request.pricingDayType()).active(request.active()).build());
    return toResponse(promotion);
  }

  @Override
  @Transactional
  public PromotionResponse updatePromotionStatus(Long promotionId,
      UpdateActiveStatusRequest request) {
    PromotionCampaign promotion = this.promotionCampaignRepository.findById(promotionId)
        .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Promotion not found."));
    promotion.setActive(request.active());
    return toResponse(promotion);
  }

  @Override
  @Transactional(readOnly = true)
  public List<CouponResponse> getCoupons() {
    return this.couponRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse)
        .toList();
  }

  @Override
  @Transactional
  public CouponResponse createCoupon(CreateCouponRequest request) {
    validateDiscountWindow(request.startDate(), request.endDate());
    validateDiscountValue(request.discountType(), request.discountValue());

    String normalizedCode = normalizeCouponCode(request.code());
    if (this.couponRepository.existsByCodeIgnoreCase(normalizedCode)) {
      throw new BusinessException(HttpStatus.CONFLICT, "Coupon code already exists.");
    }

    Coupon coupon = this.couponRepository.save(Coupon.builder().code(normalizedCode)
        .name(request.name()).description(request.description())
        .discountType(request.discountType()).discountValue(request.discountValue())
        .startDate(request.startDate()).endDate(request.endDate()).guestTier(request.guestTier())
        .minPeople(request.minPeople()).minDurationHours(request.minDurationHours())
        .pricingDayType(request.pricingDayType()).usageLimit(request.usageLimit()).usedCount(0)
        .active(request.active()).build());
    return toResponse(coupon);
  }

  @Override
  @Transactional
  public CouponResponse updateCouponStatus(Long couponId, UpdateActiveStatusRequest request) {
    Coupon coupon = this.couponRepository.findById(couponId)
        .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Coupon not found."));
    coupon.setActive(request.active());
    return toResponse(coupon);
  }

  private List<PricingPackageResponse> buildCatalogPackages(List<PricingRule> rules, LocalDate date,
      Integer numberOfPeople, PricingDayType pricingDayType, String couponCode) {
    List<PricingPackageResponse> packages = new ArrayList<>();

    for (PricingRule rule : rules) {
      packages.add(toCatalogPackage(rule, rule.getDurationHours(), date, numberOfPeople,
          pricingDayType, couponCode));
    }

    for (PricingRule baseRule : findExtendableBaseRules(rules)) {
      for (int durationHours = baseRule.getDurationHours() + 1;
          durationHours <= this.maxBookingHours; durationHours++) {
        if (hasExactRule(rules, baseRule, durationHours)) {
          continue;
        }
        packages.add(toCatalogPackage(baseRule, durationHours, date, numberOfPeople,
            pricingDayType, couponCode));
      }
    }

    return packages.stream()
        .sorted(Comparator.comparing(PricingPackageResponse::windowStart)
            .thenComparing(PricingPackageResponse::durationHours))
        .toList();
  }

  private List<PricingRule> findExtendableBaseRules(List<PricingRule> rules) {
    List<PricingRule> baseRules = new ArrayList<>();

    for (PricingRule rule : rules) {
      if (!isExtendableWindow(rule)) {
        continue;
      }
      PricingRule existing = baseRules.stream().filter(candidate -> sameWindow(candidate, rule))
          .findFirst().orElse(null);
      if (existing == null) {
        baseRules.add(rule);
        continue;
      }
      if (rule.getDurationHours() > existing.getDurationHours()) {
        baseRules.remove(existing);
        baseRules.add(rule);
      }
    }
    return baseRules;
  }

  private boolean hasExactRule(List<PricingRule> rules, PricingRule baseRule, Integer durationHours) {
    return rules.stream().anyMatch(rule -> sameWindow(rule, baseRule)
        && rule.getDurationHours().equals(durationHours));
  }

  private boolean sameWindow(PricingRule left, PricingRule right) {
    return left.getWindowStart().equals(right.getWindowStart())
        && left.getWindowEnd().equals(right.getWindowEnd());
  }

  private boolean isExtendableWindow(PricingRule rule) {
    return !(rule.getWindowStart().equals(MIDNIGHT_SESSION_START)
        && rule.getWindowEnd().equals(MIDNIGHT_SESSION_END));
  }

  private PricingPackageResponse toCatalogPackage(PricingRule rule, Integer requestedDurationHours,
      LocalDate date, Integer numberOfPeople, PricingDayType pricingDayType, String couponCode) {
    PricingQuoteDetails details = calculateForRule(rule, requestedDurationHours, date,
        numberOfPeople, pricingDayType, couponCode);
    return new PricingPackageResponse(rule.getId(), buildPackageLabel(rule, requestedDurationHours),
        rule.getWindowStart(), rule.getWindowEnd(), requestedDurationHours,
        details.baseDurationHours(), details.extraHourCount(),
        details.extraHourChargePerPerson(), details.originalPricePerPerson(),
        details.discountedPricePerPerson(), details.originalTotalPrice(),
        details.discountedTotalPrice(), details.promotionName(), details.couponCode());
  }

  private String buildPackageLabel(PricingRule rule, Integer requestedDurationHours) {
    int extraHours = requestedDurationHours - rule.getDurationHours();
    if (extraHours <= 0) {
      return rule.getLabel();
    }
    return rule.getLabel() + " + 加鐘 " + extraHours + " 小時";
  }

  private PricingQuoteDetails calculateForRule(PricingRule rule, Integer requestedDurationHours,
      LocalDate pricingDate, Integer numberOfPeople, PricingDayType pricingDayType,
      String couponCode) {
    int extraHours = Math.max(0, requestedDurationHours - rule.getDurationHours());
    BigDecimal originalPricePerPerson = rule.getPricePerPerson()
        .add(EXTRA_HOUR_CHARGE_PER_PERSON.multiply(BigDecimal.valueOf(extraHours)))
        .setScale(2, RoundingMode.HALF_UP);
    BigDecimal originalTotalPrice = originalPricePerPerson
        .multiply(BigDecimal.valueOf(numberOfPeople))
        .setScale(2, RoundingMode.HALF_UP);

    PromotionCampaign bestPromotion = findBestPromotion(pricingDate, rule.getGuestTier(),
        numberOfPeople, requestedDurationHours, pricingDayType, originalTotalPrice);
    BigDecimal totalAfterPromotion = applyDiscount(originalTotalPrice,
        bestPromotion == null ? null : bestPromotion.getDiscountType(),
        bestPromotion == null ? null : bestPromotion.getDiscountValue());
    BigDecimal promotionDiscountAmount = originalTotalPrice.subtract(totalAfterPromotion)
        .setScale(2, RoundingMode.HALF_UP);

    String normalizedCouponCode = normalizeCouponCode(couponCode);
    Coupon appliedCoupon = null;
    BigDecimal totalAfterCoupon = totalAfterPromotion;
    if (normalizedCouponCode != null) {
      appliedCoupon = getApplicableCoupon(normalizedCouponCode, pricingDate, rule.getGuestTier(),
          numberOfPeople, requestedDurationHours, pricingDayType);
      totalAfterCoupon = applyDiscount(totalAfterPromotion, appliedCoupon.getDiscountType(),
          appliedCoupon.getDiscountValue());
    }
    BigDecimal couponDiscountAmount = totalAfterPromotion.subtract(totalAfterCoupon)
        .setScale(2, RoundingMode.HALF_UP);

    return new PricingQuoteDetails(pricingDayType.name(), rule.getGuestTier().name(),
        originalPricePerPerson,
        totalAfterCoupon.divide(BigDecimal.valueOf(numberOfPeople), 2, RoundingMode.HALF_UP),
        originalTotalPrice, totalAfterCoupon, promotionDiscountAmount, couponDiscountAmount,
        bestPromotion == null ? null : bestPromotion.getName(),
        appliedCoupon == null ? null : appliedCoupon.getCode(), rule.getDurationHours(),
        extraHours, extraHours > 0 ? EXTRA_HOUR_CHARGE_PER_PERSON : BigDecimal.ZERO);
  }

  private PromotionCampaign findBestPromotion(LocalDate pricingDate, GuestTier guestTier,
      Integer numberOfPeople, Integer durationHours, PricingDayType pricingDayType,
      BigDecimal originalTotalPrice) {
    PromotionCampaign bestPromotion = null;
    BigDecimal bestTotalPrice = originalTotalPrice;

    for (PromotionCampaign promotion :
        this.promotionCampaignRepository.findAllByOrderByCreatedAtDesc()) {
      if (!matchesPromotion(promotion, pricingDate, guestTier, numberOfPeople, durationHours,
          pricingDayType)) {
        continue;
      }

      BigDecimal discounted = applyDiscount(originalTotalPrice, promotion.getDiscountType(),
          promotion.getDiscountValue());
      if (discounted.compareTo(bestTotalPrice) < 0) {
        bestPromotion = promotion;
        bestTotalPrice = discounted;
      }
    }
    return bestPromotion;
  }

  private Coupon getApplicableCoupon(String couponCode, LocalDate pricingDate, GuestTier guestTier,
      Integer numberOfPeople, Integer durationHours, PricingDayType pricingDayType) {
    Coupon coupon = this.couponRepository.findByCodeIgnoreCase(couponCode)
        .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "Coupon code is invalid."));

    if (!matchesCoupon(coupon, pricingDate, guestTier, numberOfPeople, durationHours,
        pricingDayType)) {
      throw new BusinessException(HttpStatus.BAD_REQUEST,
          "Coupon cannot be used for this date, guest count, or duration.");
    }
    return coupon;
  }

  private boolean matchesPromotion(PromotionCampaign promotion, LocalDate pricingDate,
      GuestTier guestTier, Integer numberOfPeople, Integer durationHours,
      PricingDayType pricingDayType) {
    return promotion.isActive() && !pricingDate.isBefore(promotion.getStartDate())
        && !pricingDate.isAfter(promotion.getEndDate())
        && (promotion.getGuestTier() == null || promotion.getGuestTier() == guestTier)
        && (promotion.getMinPeople() == null || numberOfPeople >= promotion.getMinPeople())
        && (promotion.getMinDurationHours() == null
            || durationHours >= promotion.getMinDurationHours())
        && (promotion.getPricingDayType() == null
            || promotion.getPricingDayType() == pricingDayType);
  }

  private boolean matchesCoupon(Coupon coupon, LocalDate pricingDate, GuestTier guestTier,
      Integer numberOfPeople, Integer durationHours, PricingDayType pricingDayType) {
    return coupon.isActive() && !pricingDate.isBefore(coupon.getStartDate())
        && !pricingDate.isAfter(coupon.getEndDate())
        && (coupon.getGuestTier() == null || coupon.getGuestTier() == guestTier)
        && (coupon.getMinPeople() == null || numberOfPeople >= coupon.getMinPeople())
        && (coupon.getMinDurationHours() == null || durationHours >= coupon.getMinDurationHours())
        && (coupon.getPricingDayType() == null || coupon.getPricingDayType() == pricingDayType)
        && (coupon.getUsageLimit() == null || coupon.getUsedCount() < coupon.getUsageLimit());
  }

  private boolean matchesWindow(PricingRule rule, LocalDateTime startTime) {
    LocalTime start = startTime.toLocalTime();
    return !start.isBefore(rule.getWindowStart()) && !start.isAfter(rule.getWindowEnd());
  }

  private PricingDayType resolvePricingDayType(LocalDate date) {
    DayOfWeek dayOfWeek = date.getDayOfWeek();
    if (dayOfWeek == DayOfWeek.FRIDAY || dayOfWeek == DayOfWeek.SATURDAY
        || dayOfWeek == DayOfWeek.SUNDAY
        || this.holidayDateRepository.existsByHolidayDateAndActiveTrue(date)) {
      return PricingDayType.HOLIDAY;
    }
    return PricingDayType.WEEKDAY;
  }

  private BigDecimal applyDiscount(BigDecimal baseAmount, DiscountType discountType,
      BigDecimal discountValue) {
    if (discountType == null || discountValue == null) {
      return baseAmount.setScale(2, RoundingMode.HALF_UP);
    }

    if (discountType == DiscountType.PERCENTAGE) {
      BigDecimal discountMultiplier =
          BigDecimal.ONE.subtract(discountValue.divide(new BigDecimal("100"), 4,
              RoundingMode.HALF_UP));
      return baseAmount.multiply(discountMultiplier).max(BigDecimal.ZERO)
          .setScale(2, RoundingMode.HALF_UP);
    }

    return baseAmount.subtract(discountValue).max(BigDecimal.ZERO).setScale(2,
        RoundingMode.HALF_UP);
  }

  private void validateDiscountWindow(LocalDate startDate, LocalDate endDate) {
    if (endDate.isBefore(startDate)) {
      throw new BusinessException(HttpStatus.BAD_REQUEST,
          "End date must not be earlier than start date.");
    }
  }

  private void validateDiscountValue(DiscountType discountType, BigDecimal discountValue) {
    if (discountType == DiscountType.PERCENTAGE
        && discountValue.compareTo(new BigDecimal("100")) > 0) {
      throw new BusinessException(HttpStatus.BAD_REQUEST,
          "Percentage discount must not be greater than 100.");
    }
  }

  private String normalizeCouponCode(String couponCode) {
    if (couponCode == null || couponCode.isBlank()) {
      return null;
    }
    return couponCode.trim().toUpperCase();
  }

  private HolidayDateResponse toResponse(HolidayDate holidayDate) {
    return new HolidayDateResponse(holidayDate.getId(), holidayDate.getHolidayDate(),
        formatDateLabel(holidayDate.getHolidayDate()), holidayDate.getNote(),
        holidayDate.isActive());
  }

  private PromotionResponse toResponse(PromotionCampaign promotion) {
    return new PromotionResponse(promotion.getId(), promotion.getName(), promotion.getDescription(),
        promotion.getDiscountType().name(), promotion.getDiscountValue(), promotion.getStartDate(),
        promotion.getEndDate(), enumName(promotion.getGuestTier()), promotion.getMinPeople(),
        promotion.getMinDurationHours(), enumName(promotion.getPricingDayType()),
        promotion.isActive());
  }

  private CouponResponse toResponse(Coupon coupon) {
    return new CouponResponse(coupon.getId(), coupon.getCode(), coupon.getName(),
        coupon.getDescription(), coupon.getDiscountType().name(), coupon.getDiscountValue(),
        coupon.getStartDate(), coupon.getEndDate(), enumName(coupon.getGuestTier()),
        coupon.getMinPeople(), coupon.getMinDurationHours(),
        enumName(coupon.getPricingDayType()), coupon.getUsageLimit(), coupon.getUsedCount(),
        coupon.isActive());
  }

  private String enumName(Enum<?> value) {
    return value == null ? null : value.name();
  }

  private String formatDateLabel(LocalDate date) {
    return date.getDayOfMonth() + "/" + date.getMonthValue() + "/" + date.getYear() + " "
        + englishWeekday(date.getDayOfWeek()) + " " + chineseWeekday(date.getDayOfWeek());
  }

  private String englishWeekday(DayOfWeek dayOfWeek) {
    return switch (dayOfWeek) {
      case MONDAY -> "Monday";
      case TUESDAY -> "Tuesday";
      case WEDNESDAY -> "Wednesday";
      case THURSDAY -> "Thursday";
      case FRIDAY -> "Friday";
      case SATURDAY -> "Saturday";
      case SUNDAY -> "Sunday";
    };
  }

  private String chineseWeekday(DayOfWeek dayOfWeek) {
    return switch (dayOfWeek) {
      case MONDAY -> "\u661f\u671f\u4e00";
      case TUESDAY -> "\u661f\u671f\u4e8c";
      case WEDNESDAY -> "\u661f\u671f\u4e09";
      case THURSDAY -> "\u661f\u671f\u56db";
      case FRIDAY -> "\u661f\u671f\u4e94";
      case SATURDAY -> "\u661f\u671f\u516d";
      case SUNDAY -> "\u661f\u671f\u65e5";
    };
  }
}
