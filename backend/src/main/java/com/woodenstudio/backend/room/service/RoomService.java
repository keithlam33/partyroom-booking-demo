package com.woodenstudio.backend.room.service;

import com.woodenstudio.backend.room.dto.RoomInfoResponse;
import com.woodenstudio.backend.room.dto.UpdateRoomSettingRequest;
import com.woodenstudio.backend.room.entity.RoomSetting;

public interface RoomService {

  RoomInfoResponse getRoomInfo();

  RoomSetting getPrimaryRoom();

  RoomSetting lockPrimaryRoom();

  RoomInfoResponse updateRoom(UpdateRoomSettingRequest request);
}
