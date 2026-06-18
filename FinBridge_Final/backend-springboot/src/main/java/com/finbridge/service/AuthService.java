package com.finbridge.service;

import com.finbridge.dto.LoginRequest;
import com.finbridge.dto.LoginResponse;
import com.finbridge.dto.RegisterRequest;
import com.finbridge.entity.User;
import com.finbridge.exception.BadRequestException;
import com.finbridge.repository.UserRepository;
import com.finbridge.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public LoginResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email already registered: " + request.email());
        }
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role() != null ? request.role() : "client");
        user.setDepartment(request.department());
        user.setPhone(request.phone());
        user.setCompanyName(request.companyName());

        User saved = userRepository.save(user);
        log.info("User registered: {} role={}", saved.getEmail(), saved.getRole());
        return toLoginResponse(saved);
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadRequestException("Invalid email or password");
        }
        if (!user.isActive()) {
            throw new BadRequestException("Account is deactivated");
        }
        log.info("User logged in: {}", user.getEmail());
        return toLoginResponse(user);
    }

    private LoginResponse toLoginResponse(User user) {
        String token = jwtService.generateToken(user);
        return new LoginResponse(token, user.getId(), user.getName(),
                user.getEmail(), user.getRole(), user.getDepartment());
    }
}
