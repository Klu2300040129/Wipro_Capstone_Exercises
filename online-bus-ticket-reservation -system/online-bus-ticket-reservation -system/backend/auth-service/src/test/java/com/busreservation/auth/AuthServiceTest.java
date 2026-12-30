// ==========================================================================
// AUTH SERVICE UNIT TESTS (JUnit 5 + Mockito)
// ==========================================================================
package com.busreservation.auth;

import com.busreservation.auth.dto.AuthResponse;
import com.busreservation.auth.dto.LoginRequest;
import com.busreservation.auth.dto.RegisterRequest;
import com.busreservation.auth.exception.DuplicateEmailException;
import com.busreservation.auth.exception.InvalidCredentialsException;
import com.busreservation.auth.kafka.AuthEventProducer;
import com.busreservation.auth.model.Role;
import com.busreservation.auth.model.User;
import com.busreservation.auth.repository.UserRepository;
import com.busreservation.auth.service.AuthService;
import com.busreservation.auth.service.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthEventProducer eventProducer;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerCreatesPassengerAndPublishesEvent() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Sita Ram");
        req.setEmail("sita@example.com");
        req.setPassword("Secret@123");
        req.setPhone("9876543210");
        req.setRole(Role.PASSENGER);

        User saved = new User();
        saved.setId(10L);
        saved.setFullName("Sita Ram");
        saved.setEmail("sita@example.com");
        saved.setRole(Role.PASSENGER);
        saved.setActive(true);

        when(userRepository.existsByEmail("sita@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Secret@123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenReturn(saved);
        when(jwtService.generateToken(saved)).thenReturn("mock-jwt");
        when(jwtService.getExpirationMs()).thenReturn(86400000L);

        AuthResponse response = authService.register(req);

        assertNotNull(response);
        assertEquals("mock-jwt", response.getToken());
        assertEquals("sita@example.com", response.getUser().getEmail());
        verify(eventProducer, times(1)).publishUserRegistered(saved);
    }

    @Test
    void registerRejectsDuplicateEmail() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Dup User");
        req.setEmail("dup@example.com");
        req.setPassword("Secret@123");

        when(userRepository.existsByEmail("dup@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> authService.register(req));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginSucceedsWithValidCredentials() {
        LoginRequest req = new LoginRequest();
        req.setEmail("ravi@example.com");
        req.setPassword("Pass@123");

        User user = new User();
        user.setId(1L);
        user.setFullName("Ravi Kumar");
        user.setEmail("ravi@example.com");
        user.setPassword("encoded");
        user.setRole(Role.PASSENGER);
        user.setActive(true);

        when(userRepository.findByEmail("ravi@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Pass@123", "encoded")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(86400000L);

        AuthResponse res = authService.login(req);
        assertEquals("jwt-token", res.getToken());
        verify(jwtService, times(1)).generateToken(user);
    }

    @Test
    void loginRejectsWrongPassword() {
        LoginRequest req = new LoginRequest();
        req.setEmail("ravi@example.com");
        req.setPassword("wrong");

        User user = new User();
        user.setEmail("ravi@example.com");
        user.setPassword("encoded");
        user.setActive(true);

        when(userRepository.findByEmail("ravi@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(req));
    }
}
