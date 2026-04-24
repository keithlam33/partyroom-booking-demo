package com.woodenstudio.backend.room.repository;

import com.woodenstudio.backend.room.entity.RoomSetting;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RoomSettingRepository extends JpaRepository<RoomSetting, Long> {

  Optional<RoomSetting> findFirstByOrderByIdAsc();

  @Query(value = "select * from room_settings order by id asc limit 1 for update", nativeQuery = true)
  Optional<RoomSetting> lockPrimaryRoom();
}
