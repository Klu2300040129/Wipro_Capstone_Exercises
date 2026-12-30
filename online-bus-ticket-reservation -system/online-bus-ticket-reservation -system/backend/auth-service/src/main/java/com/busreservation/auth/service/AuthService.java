// ==========================================================================
// AUTH BUSINESS SERVICE
// Manages account registration, login authentication, and user lookup
// ==========================================================================
package com.busreservation.auth.service;

import com.busreservation.auth.dto.AuthResponse;
import com.busreservation.auth.dto.LoginRequest;
import com.busreservation.auth.dto.RegisterRequest;
import com.busreservation.auth.dto.UserResponse;
import com.busreservation.auth.exception.DuplicateEmailException;
import com.busreservation.auth.exception.InvalidCredentialsException;
import com.busreservation.auth.exception.UserNotFoundException;
import com.busreservation.auth.kafka.AuthEventProducer;
import com.busreservation.auth.model.Role;
import com.busreservation.auth.model.User;
import com.busreservation.auth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private static final Logger LOG = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthEventProducer eventProducer;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthEventProducer eventProducer
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.eventProducer = eventProducer;
    }

    // Register a new user account, persist hashed password, and publish Kafka event
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException("Email is already registered: " + normalizedEmail);
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        // Public registration supports PASSENGER or OPERATOR (ADMIN seeded internally)
        Role requestedRole = request.getRole() == null || request.getRole() == Role.ADMIN
                ? Role.PASSENGER
                : request.getRole();
        user.setRole(requestedRole);
        user.setActive(true);

        User saved = userRepository.save(user);
        LOG.info("[AUTH] Registered new user {} with role {}", saved.getEmail(), saved.getRole());

        // Emit registration event asynchronously to Kafka
        eventProducer.publishUserRegistered(saved);

        String token = jwtService.generateToken(saved);
        return new AuthResponse(token, jwtService.getExpirationMs(), UserResponse.fromEntity(saved));
    }

    // Authenticate email and password credentials and issue JWT
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        if (Boolean.FALSE.equals(user.getActive())) {
            throw new InvalidCredentialsException("User account is deactivated");
        }

        String token = jwtService.generateToken(user);
        LOG.info("[AUTH] Login succeeded for {}", user.getEmail());
        return new AuthResponse(token, jwtService.getExpirationMs(), UserResponse.fromEntity(user));
    }

    // Retrieve user profile by email address
    public UserResponse getByEmail(String email) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + email));
        return UserResponse.fromEntity(user);
    }

    // List all registered user accounts for admin dashboards
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::fromEntity)
                .toList();
    }

    // Validate JWT token string
    public boolean validateToken(String token) {
        return jwtService.isValid(token);
    }
}
