package com.medicinefinder.config;

import com.medicinefinder.model.User;
import com.medicinefinder.model.User.UserRole;
import com.medicinefinder.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create admin user if not exists
        if (!userRepository.existsByEmail("admin@medicinefinder.com")) {
            User admin = new User();
            admin.setName("Admin User");
            admin.setEmail("admin@medicinefinder.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setPhone("1234567890");
            admin.setRole(UserRole.ADMIN);
            admin.setActive(true);
            userRepository.save(admin);
        }

        // Create sample pharmacy if not exists
        if (!userRepository.existsByEmail("pharmacy@test.com")) {
            User pharmacy = new User();
            pharmacy.setName("City Pharmacy");
            pharmacy.setEmail("pharmacy@test.com");
            pharmacy.setPassword(passwordEncoder.encode("pharmacy123"));
            pharmacy.setPhone("9876543210");
            pharmacy.setLatitude(12.9716);
            pharmacy.setLongitude(77.5946);
            pharmacy.setAddress("123 Main Street, Bangalore");
            pharmacy.setRole(UserRole.PHARMACY);
            pharmacy.setActive(true);
            userRepository.save(pharmacy);
        }

        // Create sample user if not exists
        if (!userRepository.existsByEmail("user@test.com")) {
            User user = new User();
            user.setName("Test User");
            user.setEmail("user@test.com");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setPhone("5555555555");
            user.setLatitude(12.9716);
            user.setLongitude(77.5946);
            user.setAddress("456 Test Street, Bangalore");
            user.setRole(UserRole.USER);
            user.setActive(true);
            userRepository.save(user);
        }
    }
} 