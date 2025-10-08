package com.cdrc.controller;

import com.cdrc.model.Admin;
import com.cdrc.model.NGO;
import com.cdrc.repository.AdminRepository;
import com.cdrc.repository.NGORepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminController {

    private final AdminRepository adminRepo;

    @Autowired
    NGORepository ngoRepo;
    public AdminController(AdminRepository adminRepo) {
        this.adminRepo = adminRepo;
    }

    // Add this method to handle GET requests to /admin/login
    @GetMapping("/admin/login")
    public String showAdminLogin(@RequestParam(required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid credentials");
        }
        return "login";
    }

    @PostMapping("/admin/login")
    public String processLogin(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        Admin admin = adminRepo.findByEmailAndPassword(email, password);
        if (admin != null) {
            session.setAttribute("admin", admin);
            return "redirect:/admindashboard";
        } else {
            model.addAttribute("error", "Invalid credentials");
            return "login"; // Make sure this matches your template name
        }
    }

    @GetMapping("/admindashboard")
    public String showDashboard(HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login?error";
        }
        return "admindashboard";
    }

    @GetMapping("/admin/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }
    @GetMapping("/admin/approvals")
    public String showApprovals(Model model) {
        model.addAttribute("pendingNGOs", ngoRepo.findByStatus(NGO.ApprovalStatus.PENDING));
        return "admin-approvals";
    }

    @PostMapping("/admin/approve-ngo/{id}")
    public String approveNGO(@PathVariable Long id) {
        NGO ngo = ngoRepo.findById(id).orElseThrow();
        ngo.setStatus(NGO.ApprovalStatus.APPROVED);
        ngoRepo.save(ngo);
        return "redirect:/admin/approvals";
    }

    @PostMapping("/admin/reject-ngo/{id}")
    public String rejectNGO(@PathVariable Long id) {
        NGO ngo = ngoRepo.findById(id).orElseThrow();
        ngo.setStatus(NGO.ApprovalStatus.REJECTED);
        ngoRepo.save(ngo);
        return "redirect:/admin/approvals";
    }
}