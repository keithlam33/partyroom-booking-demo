package com.woodenstudio.backend.review.service;

import com.woodenstudio.backend.auth.entity.User;
import com.woodenstudio.backend.review.dto.CreateReviewRequest;
import com.woodenstudio.backend.review.dto.ReviewResponse;
import java.util.List;

public interface ReviewService {

  List<ReviewResponse> getReviews();

  ReviewResponse createReview(CreateReviewRequest request, User user);
}
