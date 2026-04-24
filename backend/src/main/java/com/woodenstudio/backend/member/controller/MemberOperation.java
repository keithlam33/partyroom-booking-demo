package com.woodenstudio.backend.member.controller;

import com.woodenstudio.backend.auth.entity.User;
import com.woodenstudio.backend.common.response.ApiResponse;
import com.woodenstudio.backend.member.dto.MemberProfileResponse;
import com.woodenstudio.backend.member.dto.UpdateMemberProfileRequest;

public interface MemberOperation {

  ApiResponse<MemberProfileResponse> getProfile(User user);

  ApiResponse<MemberProfileResponse> updateProfile(User user, UpdateMemberProfileRequest request);
}
