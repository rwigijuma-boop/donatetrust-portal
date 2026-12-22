package com.rwigi.donatetrust.controller;

import com.rwigi.donatetrust.model.User;
import com.rwigi.donatetrust.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    // 1. Onyesha ukurasa wa Login
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    // 2. Chakata taarifa za Login na kumpeleka kwenye Dashboard husika
    @PostMapping("/login")
    public String processLogin(@RequestParam String email,
                               @RequestParam String password,
                               HttpSession session,
                               Model model) {
        Optional<User> optionalUser = userRepository.findByEmail(email.trim());

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            if (user.getPassword().equals(password)) {
                // Hifadhi taarifa za mtumiaji kwenye session
                session.setAttribute("loggedInUser", user);

                // Mpeleke kwenye Dashboard kulingana na Role yake
                String role = (user.getRole() != null) ? user.getRole().toUpperCase() : "DONOR";
                return switch (role) {
                    case "ADMIN" -> "redirect:/admin/dashboard";
                    case "CAMPAIGN_CREATOR" -> "redirect:/creator/dashboard";
                    default -> "redirect:/donor/dashboard";
                };
            }
        }

        model.addAttribute("error", "Email au Password si sahihi. Tafadhali jaribu tena.");
        return "login";
    }

    // 3. Onyesha ukurasa wa Register
    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    // 4. Hifadhi mtumiaji mpya kwenye Database
    @PostMapping("/register")
    public String processRegister(@RequestParam String fullName,
                                  @RequestParam String email,
                                  @RequestParam String password,
                                  @RequestParam(defaultValue = "DONOR") String role,
                                  Model model) {
        if (userRepository.findByEmail(email.trim()).isPresent()) {
            model.addAttribute("error", "Email hii tayari imeshasajiliwa. Tafadhali tumia nyingine au ingia (Login).");
            return "register";
        }

        User newUser = new User();
        newUser.setFullName(fullName.trim());
        newUser.setEmail(email.trim());
        newUser.setPassword(password);
        newUser.setRole(role);
        newUser.setIsVerified(false);

        userRepository.save(newUser);

        return "redirect:/login?registered=true";
    }

    // 5. Kutoka kwenye mfumo (Logout)
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=true";
    }
}