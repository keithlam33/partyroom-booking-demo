package com.woodenstudio.backend.review.controller;

import com.woodenstudio.backend.auth.entity.User;
import com.woodenstudio.backend.common.response.ApiResponse;
import com.woodenstudio.backend.review.dto.CreateReviewRequest;
import com.woodenstudio.backend.review.dto.ReviewResponse;
import java.util.List;

public interface ReviewOperation {

  ApiResponse<List<ReviewResponse>> getReviews();

  ApiResponse<ReviewResponse> createReview(User user, CreateReviewRequest request);
}
