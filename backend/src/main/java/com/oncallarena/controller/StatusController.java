package com.oncallarena.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.time.Instant;


@Controller
public class StatusController {

    @GetMapping("/status")
    public String status(Model model) {
        model.addAttribute("appName", "OnCall Arena");
        model.addAttribute("serverTime", Instant.now().toString());
        model.addAttribute("status", "UP");
        return "status";
    }
}