package com.example.minibanking.service;

import com.example.minibanking.entity.User;
import com.example.minibanking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public boolean authenticateUser(String username, String password) {
        System.out.println(" Login attempt for username: " + username);

        User user = userRepository.findByUsername(username).orElse(null);
        System.out.println("User found in database: " + (user != null));

        if (user != null) {
            System.out.println("Stored password: " + user.getPassword());
            System.out.println("Input password: " + password);

            boolean passwordMatch = passwordEncoder.matches(password, user.getPassword());
            System.out.println("Password match result: " + passwordMatch);

            return passwordMatch;
        }

        System.out.println("User not found in database");
        return false;
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    // Method to create user with encoded password
    public User createUser(String username, String plainPassword, String role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(plainPassword));
        user.setRole(role);
        return userRepository.save(user);
    }
}