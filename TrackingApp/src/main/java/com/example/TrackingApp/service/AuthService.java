package com.example.TrackingApp.service;


import com.example.TrackingApp.dto.LoginRequest;
import com.example.TrackingApp.dto.LoginResponse;
import com.example.TrackingApp.dto.RegisterRequest;
import com.example.TrackingApp.entity.User;
import com.example.TrackingApp.repository.UserRepository;
import com.example.TrackingApp.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
//
//@Service
//@RequiredArgsConstructor
//public class AuthService {
//
//    private final UserRepository userRepository;
//    private final JwtUtil jwtUtil;
//    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
//
//    public LoginResponse login(LoginRequest req) {
//
//        // Only company emails allowed
//        if (!req.getEmail().endsWith("@iwebte.com")) {
//            return new LoginResponse(false, null, null,
//                    "INVALID_COMPANY_EMAIL");
//        }
//
//        User user = userRepository.findByEmail(req.getEmail())
//                .orElse(null);
//
//        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
//            return new LoginResponse(false, null, null, "INVALID_CREDENTIALS");
//        }
//
//        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
//
//        // Redirect Logic
//        String redirect;
//        if (user.getRole() == User.Role.ADMIN) {
//            redirect = "/portal-select"; // screenshot #2
//        } else {
//            redirect = "/employee-dashboard";
//        }
//
//        return new LoginResponse(true, token, user.getRole().name(), redirect);
//    }
//
////    public @Nullable Object register(RegisterRequest request) {
////    }
//
//
//
//    public Object register(RegisterRequest request) {
//        if (!request.getEmail().endsWith("@company.com")) {
//            Map.of("success", false, "message", "Only company emails allowed");
//        }
//
//        // more code...
//    }
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest req) {

        if (!req.getEmail().endsWith("@iwebte.com")) {
            return new LoginResponse(false, null, null, "INVALID_COMPANY_EMAIL");
        }

        User user = userRepository.findByEmail(req.getEmail()).orElse(null);

        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            return new LoginResponse(false, null, null, "INVALID_CREDENTIALS");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        String redirect = (user.getRole() == User.Role.ADMIN)
                ? "/portal-select"
                : "/employee-dashboard";

        return new LoginResponse(true, token, user.getRole().name(), redirect);
    }


    public Object register(RegisterRequest request) {

        if (!request.getEmail().endsWith("@iwebte.com")) {
            return Map.of(
                    "success", false,
                    "message", "Only company emails allowed"
            );
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return Map.of(
                    "success", false,
                    "message", "User already exists"
            );
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(User.Role.valueOf(request.getRole().toUpperCase()));

        userRepository.save(user);

        return Map.of(
                "success", true,
                "message", "User registered successfully"
        );
    }
}
