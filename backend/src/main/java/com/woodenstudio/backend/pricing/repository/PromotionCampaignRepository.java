package com.woodenstudio.backend.pricing.repository;

import com.woodenstudio.backend.pricing.entity.PromotionCampaign;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromotionCampaignRepository extends JpaRepository<PromotionCampaign, Long> {

  List<PromotionCampaign> findAllByOrderByCreatedAtDesc();
}
