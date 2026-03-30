package com.shiftmanager.app.controller;

import com.shiftmanager.app.model.User;
import com.shiftmanager.app.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.Period;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String loginPage() {
        return "login"; 
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register"; 
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String username, 
                               @RequestParam String password, 
                               @RequestParam String role,
                               @RequestParam String fullName,
                               @RequestParam String dob,
                               @RequestParam String aadharNumber,
                               @RequestParam String fathersName,
                               @RequestParam String email,
                               @RequestParam String designation,
                               @RequestParam String phoneNumber,
                               @RequestParam String address) {
        
        LocalDate parsedDob = LocalDate.parse(dob);
        int age = Period.between(parsedDob, LocalDate.now()).getYears();
        
        if (age < 18) {
            return "redirect:/register?errorAge"; 
        }
        if (age > 80) {
            return "redirect:/register?errorTooOld";
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.setRole(role);
        
        newUser.setFullName(fullName);
        newUser.setDob(parsedDob); 
        newUser.setAadharNumber(aadharNumber);
        newUser.setFathersName(fathersName);
        newUser.setEmail(email);
        newUser.setDesignation(designation);
        newUser.setPhoneNumber(phoneNumber);
        newUser.setAddress(address);
        
        userService.saveUser(newUser);
        return "redirect:/login?registered";
    }
}