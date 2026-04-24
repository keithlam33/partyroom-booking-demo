package com.woodenstudio.backend.pricing.repository;

import com.woodenstudio.backend.pricing.entity.Coupon;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponRepository extends JpaRepository<Coupon, Long> {

  boolean existsByCodeIgnoreCase(String code);

  Optional<Coupon> findByCodeIgnoreCase(String code);

  List<Coupon> findAllByOrderByCreatedAtDesc();
}
