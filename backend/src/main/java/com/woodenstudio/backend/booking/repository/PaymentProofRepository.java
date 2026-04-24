package com.woodenstudio.backend.booking.repository;

import com.woodenstudio.backend.booking.entity.PaymentProof;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentProofRepository extends JpaRepository<PaymentProof, Long> {

  List<PaymentProof> findAllByBookingIdOrderBySubmittedAtDesc(Long bookingId);

  Optional<PaymentProof> findTopByBookingIdOrderBySubmittedAtDesc(Long bookingId);
}
