package com.woodenstudio.backend.room.controller;

import com.woodenstudio.backend.common.response.ApiResponse;
import com.woodenstudio.backend.room.dto.RoomInfoResponse;
import com.woodenstudio.backend.room.dto.UpdateRoomSettingRequest;

public interface RoomOperation {

  ApiResponse<RoomInfoResponse> getRoom();

  ApiResponse<RoomInfoResponse> updateRoom(UpdateRoomSettingRequest request);
}
