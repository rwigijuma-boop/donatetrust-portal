package com.rwigi.donatetrust.repository;

import com.rwigi.donatetrust.model.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {
    List<Campaign> findAllByOrderByIdDesc();
}