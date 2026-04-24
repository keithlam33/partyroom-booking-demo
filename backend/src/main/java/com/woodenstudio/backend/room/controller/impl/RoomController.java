package com.woodenstudio.backend.room.controller.impl;

import com.woodenstudio.backend.common.response.ApiResponse;
import com.woodenstudio.backend.room.controller.RoomOperation;
import com.woodenstudio.backend.room.dto.RoomInfoResponse;
import com.woodenstudio.backend.room.dto.UpdateRoomSettingRequest;
import com.woodenstudio.backend.room.service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RoomController implements RoomOperation {

  private final RoomService roomService;

  @GetMapping("/api/room")
  @Override
  public ApiResponse<RoomInfoResponse> getRoom() {
    return ApiResponse.success(this.roomService.getRoomInfo());
  }

  @PutMapping("/api/admin/room")
  @Override
  public ApiResponse<RoomInfoResponse> updateRoom(@Valid @RequestBody UpdateRoomSettingRequest request) {
    return ApiResponse.success(this.roomService.updateRoom(request), "Room setting updated.");
  }
}
