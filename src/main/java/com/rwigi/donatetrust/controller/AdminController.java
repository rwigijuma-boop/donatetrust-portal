package com.rwigi.donatetrust.controller;

import com.rwigi.donatetrust.model.Campaign;
import com.rwigi.donatetrust.model.Expense;
import com.rwigi.donatetrust.model.User;
import com.rwigi.donatetrust.repository.CampaignRepository;
import com.rwigi.donatetrust.repository.DonationRepository;
import com.rwigi.donatetrust.repository.ExpenseRepository;
import com.rwigi.donatetrust.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @GetMapping("/dashboard")
    public String adminDashboard(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("loggedInUser");
        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            return "redirect:/login";
        }

        List<User> users = userRepository.findAll();
        List<Campaign> campaigns = campaignRepository.findAllByOrderByIdDesc();
        List<Expense> expenses = expenseRepository.findAll();

        double totalRaised = campaigns.stream()
                .mapToDouble(c -> c.getRaisedAmount() != null ? c.getRaisedAmount() : 0.0)
                .sum();
        double totalExpenses = expenses.stream()
                .mapToDouble(e -> e.getAmount() != null ? e.getAmount() : 0.0)
                .sum();

        model.addAttribute("user", currentUser);
        model.addAttribute("users", users);
        model.addAttribute("campaigns", campaigns);
        model.addAttribute("expenses", expenses);
        model.addAttribute("totalRaised", totalRaised);
        model.addAttribute("totalExpenses", totalExpenses);
        model.addAttribute("totalDonationsCount", donationRepository.count());

        return "admin-dashboard";
    }

    @PostMapping("/expenses/add")
    public String addExpense(@RequestParam String category,
                             @RequestParam Double amount,
                             HttpSession session) {
        User currentUser = (User) session.getAttribute("loggedInUser");
        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            return "redirect:/login";
        }

        Expense expense = new Expense();
        expense.setCategory(category.trim());
        expense.setAmount(amount);
        expenseRepository.save(expense);

        return "redirect:/admin/dashboard?expenseAdded=true";
    }

    @PostMapping("/users/verify/{id}")
    public String toggleVerifyUser(@PathVariable Long id, HttpSession session) {
        User currentUser = (User) session.getAttribute("loggedInUser");
        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            return "redirect:/login";
        }

        userRepository.findById(id).ifPresent(u -> {
            u.setIsVerified(u.getIsVerified() == null || !u.getIsVerified());
            userRepository.save(u);
        });

        return "redirect:/admin/dashboard?updated=true";
    }

    @PostMapping("/campaigns/delete/{id}")
    public String deleteCampaign(@PathVariable Long id, HttpSession session) {
        User currentUser = (User) session.getAttribute("loggedInUser");
        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            return "redirect:/login";
        }

        campaignRepository.deleteById(id);
        return "redirect:/admin/dashboard?deleted=true";
    }
}