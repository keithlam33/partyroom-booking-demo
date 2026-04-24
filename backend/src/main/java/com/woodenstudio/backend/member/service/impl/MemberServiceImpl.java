package com.woodenstudio.backend.member.service.impl;

import com.woodenstudio.backend.auth.entity.User;
import com.woodenstudio.backend.common.exception.BusinessException;
import com.woodenstudio.backend.member.dto.MemberProfileResponse;
import com.woodenstudio.backend.member.dto.UpdateMemberProfileRequest;
import com.woodenstudio.backend.member.entity.MemberProfile;
import com.woodenstudio.backend.member.repository.MemberProfileRepository;
import com.woodenstudio.backend.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

  private final MemberProfileRepository memberProfileRepository;

  @Override
  public MemberProfileResponse getProfile(User user) {
    MemberProfile profile = getEntity(user);
    return toResponse(profile);
  }

  @Override
  @Transactional
  public MemberProfileResponse updateProfile(User user, UpdateMemberProfileRequest request) {
    MemberProfile profile = getEntity(user);
    profile.setPhoneNumber(normalizePhoneNumber(request.phoneNumber()));
    return toResponse(profile);
  }

  @Override
  public MemberProfile getEntity(User user) {
    return this.memberProfileRepository.findByUserId(user.getId())
        .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Member profile not found."));
  }

  private MemberProfileResponse toResponse(MemberProfile profile) {
    return new MemberProfileResponse(profile.getUser().getId(), profile.getUser().getEmail(),
        profile.getUser().getRole().name(), profile.getPhoneNumber(), profile.getJoinDate());
  }

  private String normalizePhoneNumber(String phoneNumber) {
    if (phoneNumber == null) {
      return null;
    }
    String normalized = phoneNumber.trim();
    return normalized.isEmpty() ? null : normalized;
  }
}