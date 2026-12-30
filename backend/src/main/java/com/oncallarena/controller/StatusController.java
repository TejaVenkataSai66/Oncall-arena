package com.oncallarena.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
public class StatusController {

    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of(
                "appName", "OnCall Arena",
                "status", "UP",
                "serverTime", Instant.now().toString()
        );
    }
}