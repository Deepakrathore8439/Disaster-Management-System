package com.cdrc.controller;

import com.cdrc.dto.UserRegistrationDTO;
import com.cdrc.model.User;
import com.cdrc.repository.UserRepository;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/register")
public class RegistrationController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/user")
    public ResponseEntity<?> registerUser(@RequestBody UserRegistrationDTO userDTO) {
        try {
            // Check if email or mobile already exists
            if (userRepository.existsByEmail(userDTO.getEmail())) {
                return ResponseEntity.badRequest().body("Email already in use");
            }
            if (userRepository.existsByMobile(userDTO.getMobile())) {
                return ResponseEntity.badRequest().body("Mobile number already in use");
            }
            
            // Convert DTO to Entity
            User user = new User();
            user.setName(userDTO.getName());
            user.setDob(userDTO.getDob());
            user.setAddress(userDTO.getAddress());
            user.setPincode(userDTO.getPincode());
            user.setMobile(userDTO.getMobile());
            user.setEmail(userDTO.getEmail());
            user.setNationality(userDTO.getNationality());
            user.setPassword(userDTO.getPassword()); // In production, encrypt this
            
            // Save new user
            userRepository.save(user);
            
            return ResponseEntity.ok().body(Map.of(
                "status", "success",
                "message", "User registered successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Registration failed: " + e.getMessage());
        }
    }
}