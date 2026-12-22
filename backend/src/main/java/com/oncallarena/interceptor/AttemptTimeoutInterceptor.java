package com.oncallarena.interceptor;

import com.oncallarena.entity.Attempt;
import com.oncallarena.repository.AttemptRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Duration;
import java.time.Instant;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class AttemptTimeoutInterceptor implements HandlerInterceptor {

    private static final Pattern ATTEMPT_ACTION_URI = Pattern.compile("^/api/attempts/(\\d+)/(clues|hints|chat|submission).*");
    private static final long HARD_SESSION_CAP_MINUTES = 60;

    private final AttemptRepository attemptRepository;

    public AttemptTimeoutInterceptor(AttemptRepository attemptRepository) {
        this.attemptRepository = attemptRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        Matcher matcher = ATTEMPT_ACTION_URI.matcher(request.getRequestURI());
        if (!matcher.matches()) {
            return true;
        }

        Long attemptId = Long.parseLong(matcher.group(1));
        Attempt attempt = attemptRepository.findById(attemptId).orElse(null);
        if (attempt == null) {
            return true; // Let controller/service return 404
        }

        if (attempt.getStatus() != Attempt.AttemptStatus.IN_PROGRESS) {
            response.setStatus(HttpStatus.CONFLICT.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Attempt is already " + attempt.getStatus() + "\"}");
            return false;
        }

        long elapsedMinutes = Duration.between(attempt.getStartedAt(), Instant.now()).toMinutes();
        if (elapsedMinutes > HARD_SESSION_CAP_MINUTES) {
            response.setStatus(HttpStatus.REQUEST_TIMEOUT.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Attempt session expired after " + HARD_SESSION_CAP_MINUTES + " minutes\"}");
            return false;
        }

        return true;
    }
}