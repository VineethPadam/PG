package com.example.pgmanagement.pg.config;

import com.example.pgmanagement.pg.entity.Customer;
import com.example.pgmanagement.pg.entity.User;
import com.example.pgmanagement.pg.enums.CustomerStatus;
import com.example.pgmanagement.pg.repository.CustomerRepository;
import com.example.pgmanagement.pg.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Seeds the database with default admin and customer accounts if they do not already exist.
 * This runs automatically on application startup.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor Injection
    public DataInitializer(UserRepository userRepository,
                           CustomerRepository customerRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // 1. Seed Admin User
        if (!userRepository.existsByUsername("admin")) {
            User adminUser = new User();
            adminUser.setUsername("admin");
            adminUser.setPassword(passwordEncoder.encode("admin123"));
            adminUser.setRole("ADMIN");
            adminUser.setEnabled(true);
            userRepository.save(adminUser);
            System.out.println("Seeded admin user: admin / admin123");
        }

        // 2. Seed Customer User and associated Customer Entity
        if (!userRepository.existsByUsername("customer")) {
            User customerUser = new User();
            customerUser.setUsername("customer");
            customerUser.setPassword(passwordEncoder.encode("customer123"));
            customerUser.setRole("CUSTOMER");
            customerUser.setEnabled(true);
            User savedUser = userRepository.save(customerUser);

            Customer customerEntity = new Customer();
            customerEntity.setFullName("John Doe");
            customerEntity.setPhone("9876543210");
            customerEntity.setEmail("customer@stayease.com");
            customerEntity.setAddress("Room 101, StayEase PG");
            customerEntity.setJoinDate(LocalDate.now());
            customerEntity.setStatus(CustomerStatus.ACTIVE);
            customerEntity.setUser(savedUser);
            customerRepository.save(customerEntity);

            System.out.println("Seeded customer user: customer / customer123");
        }
    }
}
