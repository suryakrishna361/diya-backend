package com.diya.backend.service;

import com.diya.backend.config.JwtUtil;
import com.diya.backend.dto.*;
import com.diya.backend.entity.Retailer;
import com.diya.backend.entity.User;
import com.diya.backend.entity.Wholesaler;
import com.diya.backend.repository.RetailerRepository;
import com.diya.backend.repository.UserRepository;
import com.diya.backend.repository.WholesalerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final WholesalerRepository wholesalerRepository; // ✅ added
    private final RetailerRepository retailerRepository; // ✅ added
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public void register(RegisterRequest req) {
        if (userRepository.findByEmail(req.getEmail()).isPresent())
            throw new RuntimeException("Email already registered");

        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(User.Role.valueOf(req.getRole().toUpperCase()))
                .isActive(true)
                .build();

        userRepository.save(user);

        // ✅ Correct reference to User.Role enum
        if (user.getRole() == User.Role.WHOLESALER) {
            Wholesaler wholesaler = Wholesaler.builder()
                    .user(user)
                    .handle("@" + user.getName().toLowerCase().replaceAll(" ", ""))
                    .businessName(user.getName())
                    .city("Not Provided")
                    .state("Not Provided")
                    .visibilityMode(Wholesaler.VisibilityMode.PUBLIC)
                    .invoiceSequence(0)
                    .build();
            wholesalerRepository.save(wholesaler);
        }

        if (user.getRole() == User.Role.RETAILER) {
            Retailer retailer = Retailer.builder()
                    .user(user)
                    .shopName(user.getName())
                    .address("Not Provided")
                    .city("Not Provided")
                    .state("Not Provided")
                    .phoneContact("Not Provided")
                    .isActive(true)
                    .build();
            retailerRepository.save(retailer);
        }
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .name(user.getName())
                .role(user.getRole().name())
                .build();
    }
}
