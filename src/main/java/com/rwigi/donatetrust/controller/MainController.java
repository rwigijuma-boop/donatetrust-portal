package com.rwigi.donatetrust.controller;

import com.rwigi.donatetrust.model.Campaign;
import com.rwigi.donatetrust.model.Donation;
import com.rwigi.donatetrust.model.Expense;
import com.rwigi.donatetrust.repository.CampaignRepository;
import com.rwigi.donatetrust.repository.DonationRepository;
import com.rwigi.donatetrust.repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class MainController {

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    // 1. Ukurasa Mkuu (Home Page)
    @GetMapping("/")
    public String home(Model model) {
        List<Campaign> campaigns = campaignRepository.findAllByOrderByIdDesc();
        List<Expense> expenses = expenseRepository.findAll();

        // Maandalizi ya data za Chart.js (Uwazi wa Matumizi)
        List<String> expenseLabels = expenses.stream().map(Expense::getCategory).toList();
        List<Double> expenseAmounts = expenses.stream().map(Expense::getAmount).toList();

        model.addAttribute("campaigns", campaigns);
        model.addAttribute("expenses", expenses);
        model.addAttribute("expenseLabels", expenseLabels);
        model.addAttribute("expenseAmounts", expenseAmounts);

        return "index";
    }

    // 2. Ukurasa wa Maelezo ya Kampeni Moja na Kuchangia
    @GetMapping("/campaign/{id}")
    public String campaignDetails(@PathVariable Long id, Model model) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Kampeni haipo: " + id));
        List<Donation> donations = donationRepository.findByCampaignIdOrderByDonatedAtDesc(id);

        model.addAttribute("campaign", campaign);
        model.addAttribute("donations", donations);
        return "campaign-details";
    }

    // 3. Kupokea Mchango Mpya (Form Submission)
    @PostMapping("/donate")
    public String processDonation(@RequestParam Long campaignId,
                                  @RequestParam String donorName,
                                  @RequestParam Double amount) {
        Campaign campaign = campaignRepository.findById(campaignId).orElseThrow();

        // Hifadhi rekodi ya mchango
        Donation donation = new Donation();
        donation.setDonorName(donorName.isBlank() ? "Anonymous Donor" : donorName);
        donation.setAmount(amount);
        donation.setCampaign(campaign);
        donationRepository.save(donation);

        // Sasisha kiasi kilichokusanywa na idadi ya wachangiaji
        double currentRaised = (campaign.getRaisedAmount() != null) ? campaign.getRaisedAmount() : 0.0;
        int currentBackers = (campaign.getBackersCount() != null) ? campaign.getBackersCount() : 0;
        campaign.setRaisedAmount(currentRaised + amount);
        campaign.setBackersCount(currentBackers + 1);
        campaignRepository.save(campaign);

        return "redirect:/campaign/" + campaignId + "?success=true";
    }
}