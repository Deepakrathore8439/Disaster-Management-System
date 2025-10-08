package com.cdrc.controller;

import com.cdrc.model.NGO;
import com.cdrc.repository.NGORepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/ngo")
public class NGOController {

    private final NGORepository ngoRepo;

    public NGOController(NGORepository ngoRepo) {
        this.ngoRepo = ngoRepo;
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("ngo", new NGO());
        return "ngo-register";
    }

    @PostMapping("/register")
    public String processRegistration(@ModelAttribute NGO ngo, Model model) {
        try {
            // Check if email already exists
            if (ngoRepo.findByEmail(ngo.getEmail()) != null) {
                model.addAttribute("error", "Email already registered");
                return "ngo-register";
            }
            
            ngo.setStatus(NGO.ApprovalStatus.PENDING);
            ngoRepo.save(ngo);
            return "redirect:/ngo/register?success";
        } catch (Exception e) {
            model.addAttribute("error", "Registration failed: " + e.getMessage());
            return "ngo-register";
        }
    }

    @GetMapping("/login")
    public String showLoginForm(@RequestParam(required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid credentials or account not approved");
        }
        return "ngo-login";
    }

    @PostMapping("/login")
    public String processLogin(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {
        
        NGO ngo = ngoRepo.findByEmail(email);
        
        if (ngo == null || !ngo.getPassword().equals(password)) {
            return "redirect:/ngo/login?error";
        }
        
        if (ngo.getStatus() != NGO.ApprovalStatus.APPROVED) {
            return "redirect:/ngo/login?error=not_approved";
        }
        
        session.setAttribute("ngo", ngo);
        return "redirect:/ngo/dashboard";
    }

    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session) {
        if (session.getAttribute("ngo") == null) {
            return "redirect:/ngo/login";
        }
        return "ngo-dashboard";
    }
}