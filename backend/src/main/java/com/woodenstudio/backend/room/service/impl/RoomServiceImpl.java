package com.woodenstudio.backend.room.service.impl;

import com.woodenstudio.backend.common.exception.BusinessException;
import com.woodenstudio.backend.room.dto.RoomInfoResponse;
import com.woodenstudio.backend.room.dto.UpdateRoomSettingRequest;
import com.woodenstudio.backend.room.entity.RoomSetting;
import com.woodenstudio.backend.room.repository.RoomSettingRepository;
import com.woodenstudio.backend.room.service.RoomService;
import java.time.LocalTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

  private final RoomSettingRepository roomSettingRepository;

  @Override
  public RoomInfoResponse getRoomInfo() {
    return toResponse(getPrimaryRoom());
  }

  @Override
  public RoomSetting getPrimaryRoom() {
    return this.roomSettingRepository.findFirstByOrderByIdAsc().orElseThrow(
        () -> new BusinessException(HttpStatus.NOT_FOUND, "Room setting is not configured."));
  }

  @Override
  @Transactional
  public RoomSetting lockPrimaryRoom() {
    return this.roomSettingRepository.lockPrimaryRoom().orElseThrow(
        () -> new BusinessException(HttpStatus.NOT_FOUND, "Room setting is not configured."));
  }

  @Override
  @Transactional
  public RoomInfoResponse updateRoom(UpdateRoomSettingRequest request) {
    RoomSetting room = getPrimaryRoom();
    room.setRoomName(request.roomName());
    room.setBaseHourlyPrice(request.baseHourlyPrice());
    room.setDepositAmount(request.depositAmount());
    room.setMaxCapacity(request.maxCapacity());
    room.setAddress(request.address());
    room.setContactPhone(request.contactPhone());
    room.setOpen24Hours(true);
    room.setBusinessHoursStart(LocalTime.MIDNIGHT);
    room.setBusinessHoursEnd(LocalTime.of(23, 30));
    return toResponse(room);
  }

  private RoomInfoResponse toResponse(RoomSetting room) {
    return new RoomInfoResponse(room.getId(), room.getRoomName(), room.getBaseHourlyPrice(),
        room.getDepositAmount(), room.getMaxCapacity(), room.getAddress(), room.getContactPhone(),
        room.getBusinessHoursStart(), room.getBusinessHoursEnd(), room.isOpen24Hours());
  }
}