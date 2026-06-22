package com.bai1.milktea.service;
import com.bai1.milktea.dto.AuthResponse;
import com.bai1.milktea.dto.LoginRequest;
import com.bai1.milktea.dto.RegisterRequest;
import com.bai1.milktea.entity.User;

import com.bai1.milktea.repository.UserRepository;
import com.bai1.milktea.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private final AuthenticationManager authenticationManager;

    public String register(RegisterRequest request) {

        if (userRepository.existsByEmail(
                request.getEmail())) {

            throw new RuntimeException(
                    "Email already exists");
        }

        User user = User.builder()
                .phone(request.getPhone())
                .email(request.getEmail())
                .password(
                        passwordEncoder.encode(
                                request.getPassword()))
                .role("ROLE_USER")
                .build();

        userRepository.save(user);

        return "Register success";
    }

    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()));

        String accessToken =
                jwtService.generateToken(
                        request.getEmail());

        String refreshToken =
                jwtService.generateToken(
                        request.getEmail());

        return new AuthResponse(
                accessToken,
                refreshToken);
    }
}
