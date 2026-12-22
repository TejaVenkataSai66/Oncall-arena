package com.oncallarena.service;

import com.oncallarena.dto.AuthResponse;
import com.oncallarena.dto.LoginRequest;
import com.oncallarena.dto.RegisterRequest;
import com.oncallarena.entity.User;
import com.oncallarena.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Deque;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

@Service
public class AuthService {

    private static final int MAX_GUEST_PER_MINUTE = 5;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final ConcurrentHashMap<String, Deque<Instant>> guestHits = new ConcurrentHashMap<>();

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalStateException("An account with this email already exists");
        }
        User user = new User();
        user.setName(req.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setProvider(User.AuthProvider.LOCAL);
        user.setRole(User.Role.PLAYER);
        user = userRepository.save(user);
        return toResponse(user);
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email().trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (user.getPasswordHash() == null || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return toResponse(user);
    }

    public AuthResponse createGuest(String clientIp) {
        enforceGuestRateLimit(clientIp);
        User guest = new User();
        guest.setName("Guest-" + UUID.randomUUID().toString().substring(0, 6));
        guest.setProvider(User.AuthProvider.GUEST);
        guest.setRole(User.Role.PLAYER);
        guest = userRepository.save(guest);
        return toResponse(guest);
    }

    private void enforceGuestRateLimit(String ip) {
        Instant cutoff = Instant.now().minusSeconds(60);
        Deque<Instant> timestamps = guestHits.computeIfAbsent(ip, k -> new ConcurrentLinkedDeque<>());
        while (!timestamps.isEmpty() && timestamps.peekFirst().isBefore(cutoff)) {
            timestamps.pollFirst();
        }
        if (timestamps.size() >= MAX_GUEST_PER_MINUTE) {
            throw new IllegalStateException("Too many guest logins. Please wait a minute.");
        }
        timestamps.addLast(Instant.now());
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(
                jwtService.generateToken(user),
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                user.getProvider().name()
        );
    }
}