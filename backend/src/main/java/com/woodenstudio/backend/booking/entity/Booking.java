package com.woodenstudio.backend.booking.entity;

import com.woodenstudio.backend.auth.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "bookings")
public class Booking {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 36)
  private String publicReference;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id")
  private User user;

  @Column(nullable = false)
  private String customerName;

  @Column(nullable = false)
  private String email;

  private String phoneNumber;

  @Column(nullable = false)
  private Integer numberOfPeople;

  @Column(nullable = false)
  private LocalDateTime startTime;

  @Column(nullable = false)
  private LocalDateTime endTime;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private BookingStatus status;

  @Column(nullable = false, precision = 10, scale = 2)
  private BigDecimal estimatedTotalPrice;

  @Column(precision = 10, scale = 2)
  private BigDecimal originalTotalPrice;

  @Column(nullable = false, precision = 5, scale = 4)
  private BigDecimal discountRateApplied;

  @Column(precision = 10, scale = 2)
  private BigDecimal promotionDiscountAmount;

  @Column(precision = 10, scale = 2)
  private BigDecimal couponDiscountAmount;

  @Column(length = 120)
  private String promotionSummary;

  @Column(length = 50)
  private String couponCode;

  @Column(nullable = false, precision = 10, scale = 2)
  private BigDecimal depositAmount;

  private LocalDateTime paymentDeadline;

  @Column(length = 500)
  private String notes;

  @Column(length = 500)
  private String adminNote;

  @Column(nullable = false)
  private LocalDateTime createdAt;

  private LocalDateTime confirmedAt;

  private LocalDateTime cancelledAt;

  @PrePersist
  void prePersist() {
    this.createdAt = LocalDateTime.now();
  }
}