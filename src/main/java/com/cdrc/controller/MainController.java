package com.cdrc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {

    @GetMapping("/")
    public String showindex() {
        return "index";
    }
    
    // Remove or update this mapping to avoid conflict
    @GetMapping("/login")
    public String loginPage() {
        return "redirect:/admin/login"; // Redirect to admin login
    }
    
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }
    @GetMapping("/initiative")
    public String initiativePage() {
        return "initiative";
    }
    
    @GetMapping("/guideline")
    public String guidelinePage() {
        return "guideline";
    }
    
    @GetMapping("/inventory")
    public String inventoryPage() {
        return "inventory";
    }
    
    @GetMapping("/post")
    public String postPage() {
        return "post";
    }
    
    @GetMapping("/impact")
    public String impactPage() {
        return "impact";
    }
    
    @GetMapping("/chat")
    public String chatPage() {
    	return "chat";
    }
}