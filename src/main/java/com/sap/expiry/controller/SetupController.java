package com.sap.expiry.controller;

import com.sap.expiry.entity.User;
import com.sap.expiry.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class SetupController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/setup-admin")
    @ResponseBody
    public String setupAdmin() {

        // Delete all existing admin users
        userRepository.findAll().forEach(user -> {
            if (user.getUsername().equals("admin")) {
                userRepository.delete(user);
            }
        });

        // Create fresh admin user
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole("ADMIN");
        admin.setIsActive("ACTIVE");

        userRepository.save(admin);

        return "Admin user created successfully! Username: admin | Password: admin123 | Now go to /login";
    }
}