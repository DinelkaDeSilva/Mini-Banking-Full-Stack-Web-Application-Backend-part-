package com.example.minibanking.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PasswordTestController {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/test-password")
    public String testPassword() {
        String plainPassword = "admin123";
        String storedPassword = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lbdxIeqvQoKutCn4q";

        //  new encoded password
        String newEncoded = passwordEncoder.encode(plainPassword);

        // Test if stored password matches
        boolean matches = passwordEncoder.matches(plainPassword, storedPassword);

        return "<h3>Password Test Results:</h3>" +
                "<p><strong>Plain Password:</strong> " + plainPassword + "</p>" +
                "<p><strong>Stored Password:</strong> " + storedPassword + "</p>" +
                "<p><strong>New Encoded:</strong> " + newEncoded + "</p>" +
                "<p><strong>Does stored password match?</strong> " + matches + "</p>";
    }
}