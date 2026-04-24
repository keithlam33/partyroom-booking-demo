package com.woodenstudio.backend.config;

import com.woodenstudio.backend.auth.entity.User;
import com.woodenstudio.backend.auth.entity.UserRole;
import com.woodenstudio.backend.auth.repository.UserRepository;
import com.woodenstudio.backend.member.entity.MemberProfile;
import com.woodenstudio.backend.member.repository.MemberProfileRepository;
import com.woodenstudio.backend.pricing.entity.GuestTier;
import com.woodenstudio.backend.pricing.entity.PricingDayType;
import com.woodenstudio.backend.pricing.entity.PricingRule;
import com.woodenstudio.backend.pricing.repository.PricingRuleRepository;
import com.woodenstudio.backend.room.entity.RoomSetting;
import com.woodenstudio.backend.room.repository.RoomSettingRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BootstrapDataInitializer {

  private final RoomSettingRepository roomSettingRepository;
  private final UserRepository userRepository;
  private final MemberProfileRepository memberProfileRepository;
  private final PasswordEncoder passwordEncoder;
  private final PricingRuleRepository pricingRuleRepository;
  private final JdbcTemplate jdbcTemplate;

  @Value("${app.bootstrap.admin-email:}")
  private String adminEmail;

  @Value("${app.bootstrap.admin-password:}")
  private String adminPassword;

  @EventListener(ApplicationReadyEvent.class)
  public void initialize() {
    relaxLegacyBookingColumns();
    initializeRoom();
    initializePricingRules();
    initializeAdmin();
  }

  private void relaxLegacyBookingColumns() {
    this.jdbcTemplate.execute("alter table if exists bookings alter column phone_number drop not null");
    this.jdbcTemplate.execute("alter table if exists bookings alter column payment_deadline drop not null");
  }

  private void initializeRoom() {
    RoomSetting room = this.roomSettingRepository.findFirstByOrderByIdAsc().orElse(null);
    if (room == null) {
      this.roomSettingRepository.save(RoomSetting.builder().roomName("Wooden Studio")
          .baseHourlyPrice(new BigDecimal("280.00")).depositAmount(new BigDecimal("500.00"))
          .maxCapacity(20).address("Hong Kong").contactPhone("90000000")
          .businessHoursStart(LocalTime.MIDNIGHT).businessHoursEnd(LocalTime.of(23, 30))
          .open24Hours(true).build());
      return;
    }

    if (!room.isOpen24Hours() || !LocalTime.MIDNIGHT.equals(room.getBusinessHoursStart())
        || !LocalTime.of(23, 30).equals(room.getBusinessHoursEnd())) {
      room.setOpen24Hours(true);
      room.setBusinessHoursStart(LocalTime.MIDNIGHT);
      room.setBusinessHoursEnd(LocalTime.of(23, 30));
      this.roomSettingRepository.save(room);
    }
  }

  private void initializePricingRules() {
    if (this.pricingRuleRepository.existsByActiveTrue()) {
      return;
    }
    this.pricingRuleRepository.saveAll(defaultPricingRules());
  }

  private void initializeAdmin() {
    if (!this.adminEmail.isBlank() && !this.adminPassword.isBlank()
        && this.userRepository.findByEmail(this.adminEmail).isEmpty()) {
      User admin =
          this.userRepository.save(User.builder().email(this.adminEmail)
              .passwordHash(this.passwordEncoder.encode(this.adminPassword)).role(UserRole.ADMIN)
              .build());
      this.memberProfileRepository.save(MemberProfile.builder().user(admin).joinDate(LocalDate.now())
          .displayName("Admin").phoneNumber("").discountRate(BigDecimal.ZERO).build());
    }
  }

  private List<PricingRule> defaultPricingRules() {
    return List.of(
        pricingRule(GuestTier.TWO_TO_THREE, PricingDayType.WEEKDAY, "2-3人 平日日間 4小時",
            "09:00", "23:00", 4, "168.00"),
        pricingRule(GuestTier.TWO_TO_THREE, PricingDayType.WEEKDAY, "2-3人 平日日間 5小時",
            "09:00", "23:00", 5, "188.00"),
        pricingRule(GuestTier.TWO_TO_THREE, PricingDayType.WEEKDAY, "2-3人 平日日間 6小時",
            "09:00", "23:00", 6, "208.00"),
        pricingRule(GuestTier.TWO_TO_THREE, PricingDayType.WEEKDAY, "2-3人 平日凌晨 8小時",
            "00:00", "08:00", 8, "188.00"),
        pricingRule(GuestTier.TWO_TO_THREE, PricingDayType.HOLIDAY, "2-3人 假日日間 5小時",
            "11:00", "17:00", 5, "288.00"),
        pricingRule(GuestTier.TWO_TO_THREE, PricingDayType.HOLIDAY, "2-3人 假日日間 6小時",
            "11:00", "17:00", 6, "308.00"),
        pricingRule(GuestTier.TWO_TO_THREE, PricingDayType.HOLIDAY, "2-3人 假日夜間 5小時",
            "17:30", "23:30", 5, "288.00"),
        pricingRule(GuestTier.TWO_TO_THREE, PricingDayType.HOLIDAY, "2-3人 假日夜間 6小時",
            "17:30", "23:30", 6, "308.00"),
        pricingRule(GuestTier.TWO_TO_THREE, PricingDayType.HOLIDAY, "2-3人 假日凌晨 8小時",
            "00:00", "08:00", 8, "288.00"),
        pricingRule(GuestTier.FOUR_OR_MORE, PricingDayType.WEEKDAY, "4人或以上 平日日間 5小時",
            "08:30", "23:30", 5, "158.00"),
        pricingRule(GuestTier.FOUR_OR_MORE, PricingDayType.WEEKDAY, "4人或以上 平日日間 6小時",
            "08:30", "23:30", 6, "178.00"),
        pricingRule(GuestTier.FOUR_OR_MORE, PricingDayType.WEEKDAY, "4人或以上 平日凌晨 8小時",
            "00:00", "08:00", 8, "158.00"),
        pricingRule(GuestTier.FOUR_OR_MORE, PricingDayType.HOLIDAY, "4人或以上 假日日間 5小時",
            "08:30", "23:30", 5, "178.00"),
        pricingRule(GuestTier.FOUR_OR_MORE, PricingDayType.HOLIDAY, "4人或以上 假日日間 6小時",
            "08:30", "23:30", 6, "198.00"),
        pricingRule(GuestTier.FOUR_OR_MORE, PricingDayType.HOLIDAY, "4人或以上 假日凌晨 8小時",
            "00:00", "08:00", 8, "178.00"));
  }

  private PricingRule pricingRule(GuestTier guestTier, PricingDayType pricingDayType,
      String label, String windowStart, String windowEnd, Integer durationHours,
      String pricePerPerson) {
    return PricingRule.builder().guestTier(guestTier).pricingDayType(pricingDayType)
        .label(label).windowStart(LocalTime.parse(windowStart)).windowEnd(LocalTime.parse(windowEnd))
        .durationHours(durationHours).pricePerPerson(new BigDecimal(pricePerPerson)).active(true)
        .build();
  }
}

