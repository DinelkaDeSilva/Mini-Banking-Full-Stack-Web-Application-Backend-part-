package com.example.minibanking.config;


import com.example.minibanking.entity.User;
import com.example.minibanking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class AdminUserCreator {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostConstruct
    public void createAdminUser() {

        userRepository.findByUsername("admin").ifPresent(user -> {
            userRepository.delete(user);
            System.out.println(" Deleted existing admin user");
        });


        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole("ADMIN");

        userRepository.save(admin);

        System.out.println("Admin user created successfully!");
        System.out.println("   Username: admin");
        System.out.println("   Password: admin123");
        System.out.println("   Encoded: " + admin.getPassword());
    }
}