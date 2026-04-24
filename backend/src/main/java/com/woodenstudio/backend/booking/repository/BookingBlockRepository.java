package com.woodenstudio.backend.booking.repository;

import com.woodenstudio.backend.booking.entity.BookingBlock;
import com.woodenstudio.backend.booking.entity.BookingStatus;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingBlockRepository extends JpaRepository<BookingBlock, Long> {

  @Query("select bb.blockStartTime from BookingBlock bb "
      + "where bb.blockStartTime >= :start and bb.blockStartTime < :end "
      + "and bb.booking.status in :statuses order by bb.blockStartTime asc")
  List<LocalDateTime> findBlockedSlots(@Param("start") LocalDateTime start,
      @Param("end") LocalDateTime end, @Param("statuses") Collection<BookingStatus> statuses);

  @Query("select bb.blockStartTime from BookingBlock bb "
      + "where bb.blockStartTime >= :start and bb.blockStartTime < :end "
      + "and bb.booking.status = :status order by bb.blockStartTime asc")
  List<LocalDateTime> findBlockedSlotsByStatus(@Param("start") LocalDateTime start,
      @Param("end") LocalDateTime end, @Param("status") BookingStatus status);
}
