package com.woodenstudio.backend.room.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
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
@Table(name = "room_settings")
public class RoomSetting {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String roomName;

  @Column(nullable = false, precision = 10, scale = 2)
  private BigDecimal baseHourlyPrice;

  @Column(nullable = false, precision = 10, scale = 2)
  private BigDecimal depositAmount;

  @Column(nullable = false)
  private Integer maxCapacity;

  private String address;

  private String contactPhone;

  @Column(nullable = false)
  private LocalTime businessHoursStart;

  @Column(nullable = false)
  private LocalTime businessHoursEnd;

  @Column(nullable = false)
  private boolean open24Hours;

  @Column(nullable = false)
  private LocalDateTime createdAt;

  @Column(nullable = false)
  private LocalDateTime updatedAt;

  @PrePersist
  void prePersist() {
    LocalDateTime now = LocalDateTime.now();
    this.createdAt = now;
    this.updatedAt = now;
  }

  @PreUpdate
  void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }
}
