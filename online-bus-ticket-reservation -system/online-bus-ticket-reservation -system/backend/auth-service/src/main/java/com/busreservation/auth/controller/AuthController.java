// ==========================================================================
// AUTH REST CONTROLLER
// Exposes authentication, registration, token validation, and admin user APIs
// ==========================================================================
package com.busreservation.auth.controller;

import com.busreservation.auth.dto.ApiResponse;
import com.busreservation.auth.dto.AuthResponse;
import com.busreservation.auth.dto.LoginRequest;
import com.busreservation.auth.dto.RegisterRequest;
import com.busreservation.auth.dto.UserResponse;
import com.busreservation.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Registration, Login, JWT Validation, and User Management")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new passenger or operator account")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Registration successful", response));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user credentials and receive JWT")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok("Login successful", response));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user profile")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(Authentication authentication) {
        UserResponse user = authService.getByEmail(authentication.getName());
        return ResponseEntity.ok(ApiResponse.ok("Profile fetched", user));
    }

    @GetMapping("/validate")
    @Operation(summary = "Validate a Bearer JWT token")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> validate(@RequestParam String token) {
        boolean valid = authService.validateToken(token);
        return ResponseEntity.ok(ApiResponse.ok("Token validation complete", Map.of("valid", valid)));
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all registered users (ADMIN only)")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> users = authService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.ok("Users fetched", users));
    }
}
