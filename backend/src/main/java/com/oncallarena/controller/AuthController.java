package com.oncallarena.controller;

import com.oncallarena.dto.AuthResponse;
import com.oncallarena.dto.LoginRequest;
import com.oncallarena.dto.RegisterRequest;
import com.oncallarena.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @PostMapping("/guest")
    public AuthResponse guest(HttpServletRequest req) {
        return authService.createGuest(req.getRemoteAddr());
    }
}