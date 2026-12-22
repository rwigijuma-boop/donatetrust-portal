package com.rwigi.donatetrust.controller;

import com.rwigi.donatetrust.model.Campaign;
import com.rwigi.donatetrust.model.Donation;
import com.rwigi.donatetrust.model.User;
import com.rwigi.donatetrust.repository.CampaignRepository;
import com.rwigi.donatetrust.repository.DonationRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/donor")
public class DonorController {

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    @GetMapping("/dashboard")
    public String donorDashboard(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("loggedInUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Tafuta michango yote yenye jina la mchangiaji huyu
        List<Donation> myDonations = donationRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                .filter(d -> d.getDonorName() != null && d.getDonorName().equalsIgnoreCase(currentUser.getFullName()))
                .toList();

        double totalDonated = myDonations.stream()
                .mapToDouble(d -> d.getAmount() != null ? d.getAmount() : 0.0)
                .sum();

        List<Campaign> campaigns = campaignRepository.findAllByOrderByIdDesc();

        model.addAttribute("user", currentUser);
        model.addAttribute("myDonations", myDonations);
        model.addAttribute("totalDonated", totalDonated);
        model.addAttribute("campaigns", campaigns);

        return "donor-dashboard";
    }

    @PostMapping("/donate")
    public String donateFromDashboard(@RequestParam Long campaignId,
                                      @RequestParam Double amount,
                                      HttpSession session) {
        User currentUser = (User) session.getAttribute("loggedInUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        Campaign campaign = campaignRepository.findById(campaignId).orElseThrow();

        Donation donation = new Donation();
        donation.setDonorName(currentUser.getFullName());
        donation.setAmount(amount);
        donation.setCampaign(campaign);
        donationRepository.save(donation);

        double currentRaised = (campaign.getRaisedAmount() != null) ? campaign.getRaisedAmount() : 0.0;
        int currentBackers = (campaign.getBackersCount() != null) ? campaign.getBackersCount() : 0;
        campaign.setRaisedAmount(currentRaised + amount);
        campaign.setBackersCount(currentBackers + 1);
        campaignRepository.save(campaign);

        return "redirect:/donor/dashboard?donated=true";
    }
}