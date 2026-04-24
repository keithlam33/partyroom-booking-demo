package com.woodenstudio.backend.review.repository;

import com.woodenstudio.backend.review.entity.Review;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {

  List<Review> findAllByOrderByCreatedAtDesc();
}
