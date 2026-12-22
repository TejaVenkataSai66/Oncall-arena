package com.oncallarena.security;

import com.oncallarena.entity.User;
import com.oncallarena.repository.UserRepository;
import com.oncallarena.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final String frontendOrigin;

    public OAuth2SuccessHandler(
            UserRepository userRepository,
            JwtService jwtService,
            @Value("${app.cors.allowed-origin}") String frontendOrigin) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.frontendOrigin = frontendOrigin;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest req, HttpServletResponse res, Authentication auth)
            throws IOException {
        OAuth2User oAuth2User = (OAuth2User) auth.getPrincipal();
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        User user = userRepository.findByEmail(email.toLowerCase()).orElseGet(() -> {
            User created = new User();
            created.setEmail(email.toLowerCase());
            created.setName(name != null ? name : "Player");
            created.setProvider(User.AuthProvider.GOOGLE);
            created.setRole(User.Role.PLAYER);
            return userRepository.save(created);
        });

        String token = URLEncoder.encode(jwtService.generateToken(user), StandardCharsets.UTF_8);
        res.sendRedirect(frontendOrigin + "/oauth-callback?token=" + token);
    }
}