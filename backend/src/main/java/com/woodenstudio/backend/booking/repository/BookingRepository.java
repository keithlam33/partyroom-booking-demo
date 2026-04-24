package com.woodenstudio.backend.booking.repository;

import com.woodenstudio.backend.booking.entity.Booking;
import com.woodenstudio.backend.booking.entity.BookingStatus;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {

  Optional<Booking> findByPublicReference(String publicReference);

  Optional<Booking> findByIdAndUserIdOrIdAndEmailIgnoreCase(Long id, Long userId, Long sameId,
      String email);

  Optional<Booking> findByIdAndUserId(Long id, Long userId);

  List<Booking> findAllByUserIdOrEmailIgnoreCaseOrderByCreatedAtDesc(Long userId, String email);

  List<Booking> findAllByUserIdOrderByCreatedAtDesc(Long userId);

  List<Booking> findAllByStatusOrderByCreatedAtAsc(BookingStatus status);

  List<Booking> findAllByStatusOrderByStartTimeAsc(BookingStatus status);

  List<Booking> findAllByStatusInOrderByCreatedAtDesc(Collection<BookingStatus> statuses);

  List<Booking> findAllByStatusAndPaymentDeadlineBefore(BookingStatus status, LocalDateTime deadline);
}
