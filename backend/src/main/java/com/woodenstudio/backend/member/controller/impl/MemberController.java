package com.woodenstudio.backend.member.controller.impl;

import com.woodenstudio.backend.auth.entity.User;
import com.woodenstudio.backend.common.response.ApiResponse;
import com.woodenstudio.backend.member.controller.MemberOperation;
import com.woodenstudio.backend.member.dto.MemberProfileResponse;
import com.woodenstudio.backend.member.dto.UpdateMemberProfileRequest;
import com.woodenstudio.backend.member.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MemberController implements MemberOperation {

  private final MemberService memberService;

  @GetMapping
  @Override
  public ApiResponse<MemberProfileResponse> getProfile(@AuthenticationPrincipal User user) {
    return ApiResponse.success(this.memberService.getProfile(user));
  }

  @PutMapping("/profile")
  @Override
  public ApiResponse<MemberProfileResponse> updateProfile(@AuthenticationPrincipal User user,
      @Valid @RequestBody UpdateMemberProfileRequest request) {
    return ApiResponse.success(this.memberService.updateProfile(user, request),
        "Profile updated successfully.");
  }
}
