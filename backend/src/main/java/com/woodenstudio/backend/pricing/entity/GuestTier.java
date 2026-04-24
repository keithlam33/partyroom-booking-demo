package com.woodenstudio.backend.pricing.entity;

import com.woodenstudio.backend.common.exception.BusinessException;
import org.springframework.http.HttpStatus;

public enum GuestTier {
  TWO_TO_THREE,
  FOUR_OR_MORE;

  public static GuestTier fromNumberOfPeople(int numberOfPeople) {
    if (numberOfPeople >= 2 && numberOfPeople <= 3) {
      return TWO_TO_THREE;
    }
    if (numberOfPeople >= 4) {
      return FOUR_OR_MORE;
    }
    throw new BusinessException(HttpStatus.BAD_REQUEST,
        "Price list is currently available for 2 or more people only.");
  }
}
