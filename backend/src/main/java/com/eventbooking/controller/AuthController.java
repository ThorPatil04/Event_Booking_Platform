package com.eventbooking.controller;

import com.eventbooking.dto.AuthDtos.*;
import com.eventbooking.entity.RefreshToken;
import com.eventbooking.entity.User;
import com.eventbooking.repository.UserRepository;
import com.eventbooking.security.JwtService;
import com.eventbooking.service.RefreshTokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService,
                          RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Email already registered");
        }
        User user = new User();
        user.setEmail(req.email());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setFullName(req.fullName());
        userRepository.save(user);

        return buildAuthResponse(user);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        return buildAuthResponse(user);
    }

    /**
     * Issues a new access token + rotated refresh token.
     * The old refresh token is deleted on use (rotation prevents replay attacks).
     */
    @PostMapping("/refresh")
    public AuthResponse refresh(@RequestBody RefreshRequest req) {
        RefreshToken refreshToken = refreshTokenService.verify(req.refreshToken());
        User user = refreshToken.getUser();
        refreshTokenService.revoke(req.refreshToken()); // rotate: delete old
        return buildAuthResponse(user);                  // issue new pair
    }

    @PostMapping("/logout")
    public void logout(@RequestBody RefreshRequest req) {
        refreshTokenService.revoke(req.refreshToken());
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken  = jwtService.generateToken(user.getEmail(), user.getRole().name());
        RefreshToken refresh = refreshTokenService.create(user);
        return new AuthResponse(accessToken, refresh.getToken(), user.getEmail(), user.getRole().name());
    }
}
