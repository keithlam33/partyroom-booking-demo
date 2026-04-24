package com.woodenstudio.backend.member.service;

import com.woodenstudio.backend.auth.entity.User;
import com.woodenstudio.backend.member.dto.MemberProfileResponse;
import com.woodenstudio.backend.member.dto.UpdateMemberProfileRequest;
import com.woodenstudio.backend.member.entity.MemberProfile;

public interface MemberService {

  MemberProfileResponse getProfile(User user);

  MemberProfileResponse updateProfile(User user, UpdateMemberProfileRequest request);

  MemberProfile getEntity(User user);
}
