package com.woodenstudio.backend.member.repository;

import com.woodenstudio.backend.member.entity.MemberProfile;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberProfileRepository extends JpaRepository<MemberProfile, Long> {

  @EntityGraph(attributePaths = "user")
  Optional<MemberProfile> findByUserId(Long userId);

  boolean existsByDisplayNameIgnoreCase(String displayName);

  boolean existsByDisplayNameIgnoreCaseAndUserIdNot(String displayName, Long userId);
}