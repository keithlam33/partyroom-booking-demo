package com.woodenstudio.backend.review.controller;

import com.woodenstudio.backend.auth.entity.User;
import com.woodenstudio.backend.common.response.ApiResponse;
import com.woodenstudio.backend.review.dto.CreateReviewRequest;
import com.woodenstudio.backend.review.dto.ReviewResponse;
import com.woodenstudio.backend.review.service.ReviewService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController implements ReviewOperation {

  private final ReviewService reviewService;

  @GetMapping
  @Override
  public ApiResponse<List<ReviewResponse>> getReviews() {
    return ApiResponse.success(this.reviewService.getReviews());
  }

  @PostMapping
  @Override
  public ApiResponse<ReviewResponse> createReview(@AuthenticationPrincipal User user,
      @Valid @RequestBody CreateReviewRequest request) {
    return ApiResponse.success(this.reviewService.createReview(request, user),
        "Review submitted successfully.");
  }
}
