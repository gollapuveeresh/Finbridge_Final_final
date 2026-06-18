package com.finbridge.controller;

import com.finbridge.dto.*;
import com.finbridge.entity.User;
import com.finbridge.service.AuthService;
import com.finbridge.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Authentication and user management")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final DtoMapper mapper;

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login and receive JWT token")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(mapper.toUserResponse(user));
    }

    @GetMapping("/consultants")
    @Operation(summary = "List consultants, optionally filtered by department")
    public ResponseEntity<List<UserResponse>> consultants(
            @RequestParam(required = false) String department) {
        List<User> list = department != null
                ? userService.getConsultantsByDepartment(department)
                : userService.getConsultants();
        return ResponseEntity.ok(list.stream().map(mapper::toUserResponse).toList());
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all users (admin only)")
    public ResponseEntity<List<UserResponse>> allUsers() {
        return ResponseEntity.ok(userService.getAllUsers().stream().map(mapper::toUserResponse).toList());
    }

    @PatchMapping("/users/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Toggle user active status")
    public ResponseEntity<UserResponse> toggleStatus(@PathVariable UUID id,
                                                      @RequestBody Map<String, Boolean> body) {
        return ResponseEntity.ok(mapper.toUserResponse(userService.updateActive(id, body.get("isActive"))));
    }
}
