package com.woodenstudio.backend.review.service;

import com.woodenstudio.backend.auth.entity.User;
import com.woodenstudio.backend.booking.entity.Booking;
import com.woodenstudio.backend.booking.entity.BookingStatus;
import com.woodenstudio.backend.booking.repository.BookingRepository;
import com.woodenstudio.backend.common.exception.BusinessException;
import com.woodenstudio.backend.member.repository.MemberProfileRepository;
import com.woodenstudio.backend.review.dto.CreateReviewRequest;
import com.woodenstudio.backend.review.dto.ReviewResponse;
import com.woodenstudio.backend.review.entity.Review;
import com.woodenstudio.backend.review.repository.ReviewRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

  private final ReviewRepository reviewRepository;
  private final BookingRepository bookingRepository;
  private final MemberProfileRepository memberProfileRepository;

  @Override
  public List<ReviewResponse> getReviews() {
    return this.reviewRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
  }

  @Override
  @Transactional
  public ReviewResponse createReview(CreateReviewRequest request, User user) {
    Booking booking = null;
    if (request.bookingId() != null) {
      booking = this.bookingRepository.findById(request.bookingId())
          .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Booking not found."));
      if (booking.getStatus() != BookingStatus.CONFIRMED) {
        throw new BusinessException(HttpStatus.BAD_REQUEST,
            "Only confirmed bookings can submit reviews.");
      }
    }

    Review review = this.reviewRepository.save(Review.builder().booking(booking).user(user)
        .rating(request.rating()).comment(request.comment()).build());
    return toResponse(review);
  }

  private ReviewResponse toResponse(Review review) {
    String customerName = "Guest";
    if (review.getUser() != null) {
      customerName = this.memberProfileRepository.findByUserId(review.getUser().getId())
          .map(profile -> profile.getDisplayName() == null || profile.getDisplayName().isBlank()
              ? review.getUser().getEmail()
              : profile.getDisplayName())
          .orElse(review.getUser().getEmail());
    } else if (review.getBooking() != null) {
      customerName = review.getBooking().getCustomerName();
    }
    return new ReviewResponse(review.getId(), review.getRating(), review.getComment(),
        review.getCreatedAt(), customerName);
  }
}
