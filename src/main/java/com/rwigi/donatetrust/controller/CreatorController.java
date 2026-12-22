package com.rwigi.donatetrust.controller;

import com.rwigi.donatetrust.model.Campaign;
import com.rwigi.donatetrust.model.User;
import com.rwigi.donatetrust.repository.CampaignRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/creator")
public class CreatorController {

    @Autowired
    private CampaignRepository campaignRepository;

    @GetMapping("/dashboard")
    public String creatorDashboard(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("loggedInUser");
        if (currentUser == null || !"CAMPAIGN_CREATOR".equalsIgnoreCase(currentUser.getRole())) {
            return "redirect:/login";
        }

        // Chukua kampeni zote zilizoundwa na mtumiaji huyu
        List<Campaign> myCampaigns = campaignRepository.findAllByOrderByIdDesc().stream()
                .filter(c -> c.getUser() != null && c.getUser().getId().equals(currentUser.getId()))
                .toList();

        double totalRaised = myCampaigns.stream()
                .mapToDouble(c -> c.getRaisedAmount() != null ? c.getRaisedAmount() : 0.0)
                .sum();
        int totalBackers = myCampaigns.stream()
                .mapToInt(c -> c.getBackersCount() != null ? c.getBackersCount() : 0)
                .sum();

        model.addAttribute("user", currentUser);
        model.addAttribute("myCampaigns", myCampaigns);
        model.addAttribute("totalRaised", totalRaised);
        model.addAttribute("totalBackers", totalBackers);

        return "creator-dashboard";
    }

    @PostMapping("/campaigns/create")
    public String createCampaign(@RequestParam String title,
                                 @RequestParam String description,
                                 @RequestParam(required = false) String imageUrl,
                                 @RequestParam Double targetAmount,
                                 @RequestParam(defaultValue = "30") Integer daysLeft,
                                 HttpSession session) {
        User currentUser = (User) session.getAttribute("loggedInUser");
        if (currentUser == null || !"CAMPAIGN_CREATOR".equalsIgnoreCase(currentUser.getRole())) {
            return "redirect:/login";
        }

        Campaign campaign = new Campaign();
        campaign.setUser(currentUser);
        campaign.setTitle(title.trim());
        campaign.setDescription(description.trim());
        campaign.setImageUrl(imageUrl != null ? imageUrl.trim() : "");
        campaign.setTargetAmount(targetAmount);
        campaign.setRaisedAmount(0.0);
        campaign.setBackersCount(0);
        campaign.setDaysLeft(daysLeft);

        campaignRepository.save(campaign);

        return "redirect:/creator/dashboard?created=true";
    }
}