package com.example.erauto.controller;

import com.example.erauto.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // body: {"login": "...", "password": "..."} -> {"token": "..."}
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> body) {
        return Map.of("token", authService.login(body.get("login"), body.get("password")));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestHeader(value = "X-Admin-Token", required = false) String token) {
        authService.logout(token);
    }
}
