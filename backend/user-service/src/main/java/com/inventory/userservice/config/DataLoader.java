package com.inventory.userservice.config;

import com.inventory.userservice.entity.User;
import com.inventory.userservice.entity.UserRole;
import com.inventory.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Only load data if no users exist
        if (userRepository.count() == 0) {
            loadUsers();
        }
    }

    private void loadUsers() {
        List<User> users = Arrays.asList(
            // Admin user
            User.builder()
                .username("admin")
                .email("admin@inventory.com")
                .passwordHash(passwordEncoder.encode("admin123"))
                .firstName("Admin")
                .lastName("User")
                .role(UserRole.ADMIN)
                .build(),

            // Manager user
            User.builder()
                .username("manager")
                .email("manager@inventory.com")
                .passwordHash(passwordEncoder.encode("manager123"))
                .firstName("John")
                .lastName("Manager")
                .role(UserRole.MANAGER)
                .build(),

            // Regular user
            User.builder()
                .username("user")
                .email("user@inventory.com")
                .passwordHash(passwordEncoder.encode("user123"))
                .firstName("Jane")
                .lastName("User")
                .role(UserRole.USER)
                .build(),

            // Test users
            User.builder()
                .username("testadmin")
                .email("testadmin@inventory.com")
                .passwordHash(passwordEncoder.encode("test123"))
                .firstName("Test")
                .lastName("Admin")
                .role(UserRole.ADMIN)
                .build(),

            User.builder()
                .username("testmanager")
                .email("testmanager@inventory.com")
                .passwordHash(passwordEncoder.encode("test123"))
                .firstName("Test")
                .lastName("Manager")
                .role(UserRole.MANAGER)
                .build(),

            User.builder()
                .username("testuser")
                .email("testuser@inventory.com")
                .passwordHash(passwordEncoder.encode("test123"))
                .firstName("Test")
                .lastName("User")
                .role(UserRole.USER)
                .build()
        );

        userRepository.saveAll(users);
        System.out.println("✅ User Service: Loaded " + users.size() + " users");
    }
} 