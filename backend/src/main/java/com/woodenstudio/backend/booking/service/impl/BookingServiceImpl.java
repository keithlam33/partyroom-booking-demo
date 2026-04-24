package com.woodenstudio.backend.booking.service.impl;

import com.woodenstudio.backend.auth.entity.User;
import com.woodenstudio.backend.booking.dto.AdminBookingDecisionRequest;
import com.woodenstudio.backend.booking.dto.AdminCreateBookingRequest;
import com.woodenstudio.backend.booking.dto.BookingQuoteRequest;
import com.woodenstudio.backend.booking.dto.BookingQuoteResponse;
import com.woodenstudio.backend.booking.dto.BookingResponse;
import com.woodenstudio.backend.booking.dto.CreateBookingRequest;
import com.woodenstudio.backend.booking.entity.Booking;
import com.woodenstudio.backend.booking.entity.BookingBlock;
import com.woodenstudio.backend.booking.entity.BookingStatus;
import com.woodenstudio.backend.booking.repository.BookingBlockRepository;
import com.woodenstudio.backend.booking.repository.BookingRepository;
import com.woodenstudio.backend.booking.service.BookingService;
import com.woodenstudio.backend.booking.service.PaymentProofService;
import com.woodenstudio.backend.common.exception.BusinessException;
import com.woodenstudio.backend.member.entity.MemberProfile;
import com.woodenstudio.backend.member.repository.MemberProfileRepository;
import com.woodenstudio.backend.pricing.dto.PricingQuoteDetails;
import com.woodenstudio.backend.pricing.service.PricingService;
import com.woodenstudio.backend.room.entity.RoomSetting;
import com.woodenstudio.backend.room.service.RoomService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

  private static final List<BookingStatus> ACTIVE_STATUSES =
      List.of(BookingStatus.PENDING_REVIEW, BookingStatus.CONFIRMED);

  private final BookingRepository bookingRepository;
  private final BookingBlockRepository bookingBlockRepository;
  private final MemberProfileRepository memberProfileRepository;
  private final RoomService roomService;
  private final PaymentProofService paymentProofService;
  private final PricingService pricingService;

  @Value("${app.slot-minutes}")
  private int slotMinutes;

  @Value("${app.min-booking-hours}")
  private int minBookingHours;

  @Value("${app.max-booking-hours}")
  private int maxBookingHours;

  @Value("${app.payment-hold-minutes}")
  private long paymentHoldMinutes;

  @Override
  public BookingQuoteResponse quoteBooking(BookingQuoteRequest request, User user) {
    RoomSetting room = this.roomService.getPrimaryRoom();
    LocalDateTime start = request.date().atTime(request.startTime());
    LocalDateTime end = start.plusHours(request.durationHours());
    validateQuoteInputs(start, end, request.numberOfPeople(), room);

    PricingQuoteDetails pricing =
        this.pricingService.calculatePricing(start, end, request.numberOfPeople(),
            request.couponCode());
    BigDecimal discountRate = getDiscountRate(user);
    BigDecimal estimatedTotalPrice = applyMemberDiscount(pricing.discountedTotalPrice(),
        discountRate);
    return new BookingQuoteResponse(request.numberOfPeople(), request.durationHours(), start, end,
        pricing.originalTotalPrice(), estimatedTotalPrice, pricing.originalPricePerPerson(),
        calculatePricePerPerson(estimatedTotalPrice, request.numberOfPeople()),
        pricing.promotionDiscountAmount(), pricing.couponDiscountAmount(),
        pricing.promotionName(), pricing.couponCode(), discountRate, room.getDepositAmount(),
        pricing.pricingDayType(), pricing.guestTier());
  }

  @Override
  @Transactional
  public BookingResponse createBooking(CreateBookingRequest request, User user) {
    RoomSetting room = this.roomService.lockPrimaryRoom();
    validateRequest(request, room);

    PricingQuoteDetails pricing =
        this.pricingService.calculatePricing(request.startTime(), request.endTime(),
            request.numberOfPeople(), request.couponCode());
    BigDecimal discountRate = getDiscountRate(user);
    BigDecimal estimatedTotalPrice = applyMemberDiscount(pricing.discountedTotalPrice(),
        discountRate);
    BigDecimal pricePerPerson =
        calculatePricePerPerson(estimatedTotalPrice, request.numberOfPeople());

    Booking booking = saveBooking(buildBooking(request.customerName(), request.email(),
        request.phoneNumber(), request.numberOfPeople(), request.startTime(), request.endTime(),
        BookingStatus.PENDING_REVIEW, pricing, estimatedTotalPrice, discountRate,
        room.getDepositAmount(), calculatePaymentDeadline(), request.notes(), null, user));

    this.pricingService.markCouponUsed(pricing.couponCode());
    return toResponse(booking, calculateDurationHours(booking.getStartTime(), booking.getEndTime()),
        pricePerPerson);
  }

  @Override
  @Transactional
  public BookingResponse createAdminBooking(AdminCreateBookingRequest request) {
    RoomSetting room = this.roomService.lockPrimaryRoom();
    validateAdminRequest(request, room);

    PricingQuoteDetails pricing = this.pricingService.calculatePricing(request.startTime(),
        request.endTime(), request.numberOfPeople(), null);
    BigDecimal discountRate = BigDecimal.ZERO;
    BigDecimal estimatedTotalPrice = pricing.discountedTotalPrice().setScale(2, RoundingMode.HALF_UP);
    BigDecimal pricePerPerson =
        calculatePricePerPerson(estimatedTotalPrice, request.numberOfPeople());

    String customerName = normalizeAdminCustomerName(request.customerName());
    String email = normalizeAdminEmail(request.email());

    Booking booking = saveBooking(buildBooking(customerName, email,
        request.phoneNumber(), request.numberOfPeople(), request.startTime(), request.endTime(),
        BookingStatus.CONFIRMED, pricing, estimatedTotalPrice, discountRate,
        room.getDepositAmount(), null, null, normalizeNullableValue(request.adminNote()), null));
    booking.setConfirmedAt(LocalDateTime.now());

    return toResponse(booking, calculateDurationHours(booking.getStartTime(), booking.getEndTime()),
        pricePerPerson);
  }

  @Override
  public BookingResponse getBookingByReference(String publicReference) {
    Booking booking = this.bookingRepository.findByPublicReference(publicReference)
        .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Booking not found."));
    return toResponse(booking, calculateDurationHours(booking.getStartTime(), booking.getEndTime()),
        calculatePricePerPerson(booking.getEstimatedTotalPrice(), booking.getNumberOfPeople()));
  }

  @Override
  @Transactional
  public BookingResponse cancelBookingByReference(String publicReference) {
    Booking booking = this.bookingRepository.findByPublicReference(publicReference)
        .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Booking not found."));

    if (booking.getStatus() != BookingStatus.PENDING_REVIEW) {
      throw new BusinessException(HttpStatus.BAD_REQUEST,
          "Only pending bookings can be cancelled by customer.");
    }

    booking.setStatus(BookingStatus.CANCELLED);
    booking.setCancelledAt(LocalDateTime.now());
    booking.setAdminNote("Cancelled by customer.");
    this.paymentProofService.markLatestProofReviewed(booking, "Cancelled by customer.");
    return toResponse(booking);
  }

  @Override
  public List<BookingResponse> getMyBookings(User user) {
    return this.bookingRepository
        .findAllByUserIdOrEmailIgnoreCaseOrderByCreatedAtDesc(user.getId(), user.getEmail()).stream()
        .map(this::toResponse).toList();
  }

  @Override
  public BookingResponse getMyBooking(User user, Long bookingId) {
    Booking booking = this.bookingRepository
        .findByIdAndUserIdOrIdAndEmailIgnoreCase(bookingId, user.getId(), bookingId, user.getEmail())
        .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Booking not found."));
    return toResponse(booking);
  }

  @Override
  public List<BookingResponse> getPendingBookings() {
    return this.bookingRepository.findAllByStatusOrderByCreatedAtAsc(BookingStatus.PENDING_REVIEW)
        .stream().map(this::toResponse).toList();
  }

  @Override
  public List<BookingResponse> getAllBookings() {
    return this.bookingRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
        .map(this::toResponse).toList();
  }

  @Override
  public List<BookingResponse> getConfirmedBookings() {
    return this.bookingRepository.findAllByStatusOrderByStartTimeAsc(BookingStatus.CONFIRMED)
        .stream().map(this::toResponse).toList();
  }

  @Override
  @Transactional
  public BookingResponse confirmBooking(Long bookingId, AdminBookingDecisionRequest request) {
    Booking booking = findBooking(bookingId);
    if (booking.getStatus() != BookingStatus.PENDING_REVIEW) {
      throw new BusinessException(HttpStatus.BAD_REQUEST,
          "Only pending bookings can be confirmed.");
    }
    if (!this.paymentProofService.hasPaymentProof(bookingId)) {
      throw new BusinessException(HttpStatus.BAD_REQUEST,
          "Payment proof is required before confirmation.");
    }

    booking.setStatus(BookingStatus.CONFIRMED);
    booking.setConfirmedAt(LocalDateTime.now());
    booking.setAdminNote(request.reviewNote());
    this.paymentProofService.markLatestProofReviewed(booking, request.reviewNote());
    return toResponse(booking);
  }

  @Override
  @Transactional
  public BookingResponse cancelBooking(Long bookingId, AdminBookingDecisionRequest request) {
    Booking booking = findBooking(bookingId);
    if (booking.getStatus() == BookingStatus.CANCELLED
        || booking.getStatus() == BookingStatus.EXPIRED) {
      throw new BusinessException(HttpStatus.BAD_REQUEST, "Booking is already closed.");
    }
    booking.setStatus(BookingStatus.CANCELLED);
    booking.setCancelledAt(LocalDateTime.now());
    booking.setAdminNote(request.reviewNote());
    this.paymentProofService.markLatestProofReviewed(booking, request.reviewNote());
    return toResponse(booking);
  }

  @Override
  @Transactional
  @Scheduled(fixedDelay = 300000)
  public void expireOverdueBookings() {
    List<Booking> overdueBookings = this.bookingRepository
        .findAllByStatusAndPaymentDeadlineBefore(BookingStatus.PENDING_REVIEW, LocalDateTime.now());
    overdueBookings.forEach(booking -> booking.setStatus(BookingStatus.EXPIRED));
  }

  private Booking findBooking(Long bookingId) {
    return this.bookingRepository.findById(bookingId)
        .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Booking not found."));
  }

  private void validateRequest(CreateBookingRequest request, RoomSetting room) {
    validateQuoteInputs(request.startTime(), request.endTime(), request.numberOfPeople(), room);
    if (!request.endTime().isAfter(request.startTime())) {
      throw new BusinessException(HttpStatus.BAD_REQUEST, "End time must be after start time.");
    }
    ensureSlotAvailable(request.startTime(), request.endTime());
  }

  private void validateAdminRequest(AdminCreateBookingRequest request, RoomSetting room) {
    validateQuoteInputs(request.startTime(), request.endTime(), request.numberOfPeople(), room);
    if (!request.endTime().isAfter(request.startTime())) {
      throw new BusinessException(HttpStatus.BAD_REQUEST, "End time must be after start time.");
    }
    ensureSlotAvailable(request.startTime(), request.endTime());
  }

  private void validateQuoteInputs(LocalDateTime startTime, LocalDateTime endTime,
      Integer numberOfPeople, RoomSetting room) {
    if (!endTime.isAfter(startTime)) {
      throw new BusinessException(HttpStatus.BAD_REQUEST, "End time must be after start time.");
    }

    if (!isAligned(startTime) || !isAligned(endTime)) {
      throw new BusinessException(HttpStatus.BAD_REQUEST,
          "Booking times must start on :00 or :30.");
    }
    if (Duration.between(startTime, endTime).toMinutes() % 60 != 0) {
      throw new BusinessException(HttpStatus.BAD_REQUEST,
          "Booking duration must be in whole hours.");
    }
    if (numberOfPeople > room.getMaxCapacity()) {
      throw new BusinessException(HttpStatus.BAD_REQUEST,
          "Number of people exceeds room capacity.");
    }
    Integer durationHours = calculateDurationHours(startTime, endTime);
    if (durationHours < this.minBookingHours || durationHours > this.maxBookingHours) {
      throw new BusinessException(HttpStatus.BAD_REQUEST,
          "Booking duration must be between " + this.minBookingHours + " and "
              + this.maxBookingHours + " hours.");
    }
  }

  private boolean isAligned(LocalDateTime dateTime) {
    return dateTime.getSecond() == 0 && dateTime.getNano() == 0
        && dateTime.getMinute() % this.slotMinutes == 0;
  }

  private void ensureSlotAvailable(LocalDateTime startTime, LocalDateTime endTime) {
    List<LocalDateTime> blockedSlots =
        this.bookingBlockRepository.findBlockedSlots(startTime, endTime, ACTIVE_STATUSES);
    if (!blockedSlots.isEmpty()) {
      throw new BusinessException(HttpStatus.CONFLICT,
          "Selected time range is no longer available.");
    }
  }

  private List<LocalDateTime> buildBlocks(LocalDateTime start, LocalDateTime end) {
    List<LocalDateTime> blocks = new ArrayList<>();
    LocalDateTime cursor = start;
    while (cursor.isBefore(end)) {
      blocks.add(cursor);
      cursor = cursor.plusMinutes(this.slotMinutes);
    }
    return blocks;
  }

  private Booking buildBooking(String customerName, String email, String phoneNumber,
      Integer numberOfPeople, LocalDateTime startTime, LocalDateTime endTime, BookingStatus status,
      PricingQuoteDetails pricing, BigDecimal estimatedTotalPrice, BigDecimal discountRate,
      BigDecimal depositAmount, LocalDateTime paymentDeadline, String notes, String adminNote,
      User user) {
    return Booking.builder()
        .publicReference(UUID.randomUUID().toString())
        .user(user)
        .customerName(normalizeRequiredValue(customerName, "Customer name is required."))
        .email(normalizeRequiredValue(email, "Email is required."))
        .phoneNumber(normalizeNullableValue(phoneNumber))
        .numberOfPeople(numberOfPeople)
        .startTime(startTime)
        .endTime(endTime)
        .status(status)
        .originalTotalPrice(pricing.originalTotalPrice())
        .estimatedTotalPrice(estimatedTotalPrice)
        .discountRateApplied(discountRate)
        .promotionDiscountAmount(pricing.promotionDiscountAmount())
        .couponDiscountAmount(pricing.couponDiscountAmount())
        .promotionSummary(pricing.promotionName())
        .couponCode(pricing.couponCode())
        .depositAmount(depositAmount)
        .paymentDeadline(paymentDeadline)
        .notes(normalizeNullableValue(notes))
        .adminNote(normalizeNullableValue(adminNote))
        .build();
  }

  private Booking saveBooking(Booking booking) {
    Booking saved = this.bookingRepository.save(booking);
    List<BookingBlock> blocks = buildBlocks(saved.getStartTime(), saved.getEndTime()).stream()
        .map(slot -> BookingBlock.builder().booking(saved).blockStartTime(slot).build())
        .toList();
    this.bookingBlockRepository.saveAll(blocks);
    return saved;
  }

  private BigDecimal getDiscountRate(User user) {
    if (user == null) {
      return BigDecimal.ZERO;
    }
    MemberProfile profile = this.memberProfileRepository.findByUserId(user.getId()).orElse(null);
    return profile == null ? BigDecimal.ZERO : profile.getDiscountRate();
  }

  private Integer calculateDurationHours(LocalDateTime start, LocalDateTime end) {
    long minutes = Duration.between(start, end).toMinutes();
    return Math.toIntExact(minutes / 60);
  }

  private BigDecimal applyMemberDiscount(BigDecimal totalPrice, BigDecimal discountRate) {
    BigDecimal discountMultiplier = BigDecimal.ONE.subtract(discountRate);
    return totalPrice.multiply(discountMultiplier).setScale(2, RoundingMode.HALF_UP);
  }

  private BigDecimal calculatePricePerPerson(BigDecimal totalPrice, Integer numberOfPeople) {
    return totalPrice.divide(BigDecimal.valueOf(numberOfPeople), 2, RoundingMode.HALF_UP);
  }

  private LocalDateTime calculatePaymentDeadline() {
    return LocalDateTime.now().plusMinutes(this.paymentHoldMinutes);
  }

  private String normalizeRequiredValue(String value, String message) {
    String normalized = value == null ? "" : value.trim();
    if (normalized.isEmpty()) {
      throw new BusinessException(HttpStatus.BAD_REQUEST, message);
    }
    return normalized;
  }

  private String normalizeAdminCustomerName(String customerName) {
    String normalized = normalizeNullableValue(customerName);
    return normalized == null ? "Admin booking" : normalized;
  }

  private String normalizeAdminEmail(String email) {
    String normalized = normalizeNullableValue(email);
    return normalized == null ? "walk-in@woodenstudio.local" : normalized.toLowerCase();
  }

  private String normalizeNullableValue(String value) {
    if (value == null) {
      return null;
    }
    String normalized = value.trim();
    return normalized.isEmpty() ? null : normalized;
  }

  private BookingResponse toResponse(Booking booking) {
    return toResponse(booking, calculateDurationHours(booking.getStartTime(), booking.getEndTime()),
        calculatePricePerPerson(booking.getEstimatedTotalPrice(), booking.getNumberOfPeople()));
  }

  private BookingResponse toResponse(Booking booking, Integer durationHours,
      BigDecimal pricePerPerson) {
    BigDecimal originalTotalPrice = booking.getOriginalTotalPrice() == null
        ? booking.getEstimatedTotalPrice()
        : booking.getOriginalTotalPrice();
    BigDecimal originalPricePerPerson =
        calculatePricePerPerson(originalTotalPrice, booking.getNumberOfPeople());
    return new BookingResponse(booking.getId(), booking.getPublicReference(),
        booking.getStatus().name(), booking.getCustomerName(), booking.getEmail(),
        booking.getPhoneNumber(), booking.getNumberOfPeople(), durationHours,
        booking.getStartTime(), booking.getEndTime(), originalTotalPrice,
        booking.getEstimatedTotalPrice(), originalPricePerPerson, pricePerPerson,
        booking.getPromotionDiscountAmount(), booking.getCouponDiscountAmount(),
        booking.getPromotionSummary(), booking.getCouponCode(), booking.getDiscountRateApplied(),
        booking.getDepositAmount(), booking.getCreatedAt(), booking.getPaymentDeadline(),
        booking.getNotes(), booking.getAdminNote());
  }
}
