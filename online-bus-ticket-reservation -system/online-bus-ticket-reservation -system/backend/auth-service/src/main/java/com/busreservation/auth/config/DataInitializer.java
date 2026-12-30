// ==========================================================================
// AUTH DATA INITIALIZER
// Seeds default ADMIN, OPERATOR, and PASSENGER accounts on first startup
// ==========================================================================
package com.busreservation.auth.config;

import com.busreservation.auth.model.Role;
import com.busreservation.auth.model.User;
import com.busreservation.auth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUser("System Admin", "admin@busreserve.com", "Admin@123", "9876543210", Role.ADMIN);
        seedUser("VRL Operator", "operator@busreserve.com", "Operator@123", "9876543211", Role.OPERATOR);
        seedUser("Ravi Kumar", "passenger@busreserve.com", "Passenger@123", "9876543212", Role.PASSENGER);
    }

    // Insert account only when email does not already exist
    private void seedUser(String fullName, String email, String rawPassword, String phone, Role role) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setPhone(phone);
        user.setRole(role);
        user.setActive(true);
        userRepository.save(user);
        LOG.info("[AUTH-SEED] Created demo account {} ({})", email, role);
    }
}
