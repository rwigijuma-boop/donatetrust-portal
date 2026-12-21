package com.rwigi.donatetrust.repository;

import com.rwigi.donatetrust.model.Donation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DonationRepository extends JpaRepository<Donation, Long> {
    List<Donation> findByCampaignIdOrderByDonatedAtDesc(Long campaignId);
}