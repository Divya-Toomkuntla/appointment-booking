package com.divya.booking.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class MeController {

    private final CurrentUser currentUser;

    public MeController(CurrentUser currentUser) {
        this.currentUser = currentUser;
    }

    /** Who am I? The front end uses this to check that the saved token still works. */
    @GetMapping("/api/me")
    public Map<String, String> me(Authentication authentication) {
        var u = currentUser.of(authentication);
        return Map.of("name", u.getName(), "email", u.getEmail(), "role", u.getRole().name());
    }

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
