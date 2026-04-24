package com.woodenstudio.backend.pricing.service;

import com.woodenstudio.backend.pricing.dto.CouponResponse;
import com.woodenstudio.backend.pricing.dto.CreateCouponRequest;
import com.woodenstudio.backend.pricing.dto.CreatePromotionRequest;
import com.woodenstudio.backend.pricing.dto.HolidayDateResponse;
import com.woodenstudio.backend.pricing.dto.PromotionResponse;
import com.woodenstudio.backend.pricing.dto.UpdateActiveStatusRequest;
import com.woodenstudio.backend.pricing.dto.UpsertHolidayDateRequest;
import java.time.LocalDate;
import java.util.List;

public interface PricingAdminService {

  List<HolidayDateResponse> getHolidayDates();

  HolidayDateResponse upsertHolidayDate(UpsertHolidayDateRequest request);

  void removeHolidayDate(LocalDate date);

  List<PromotionResponse> getPromotions();

  PromotionResponse createPromotion(CreatePromotionRequest request);

  PromotionResponse updatePromotionStatus(Long promotionId, UpdateActiveStatusRequest request);

  List<CouponResponse> getCoupons();

  CouponResponse createCoupon(CreateCouponRequest request);

  CouponResponse updateCouponStatus(Long couponId, UpdateActiveStatusRequest request);
}
