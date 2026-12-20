package com.example.erauto.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

// admin login: login and the password hash come from application.properties
@Service
public class AuthService {
    private final String adminLogin;
    private final String adminPasswordHash;
    private final Set<String> tokens = new HashSet<>(); // tokens of logged in admins

    public AuthService(@Value("${admin.login}") String adminLogin, @Value("${admin.password-hash}") String adminPasswordHash) {
        this.adminLogin = adminLogin;
        this.adminPasswordHash = adminPasswordHash;
    }

    public boolean isAdmin(String login, String password) {
        return adminLogin.equals(login) && adminPasswordHash.equals(CustomerService.hash(password));
    }

    // right login and password -> new random token
    public String login(String login, String password) {
        if (!isAdmin(login, password)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неверный логин или пароль");
        }
        String token = UUID.randomUUID().toString();
        tokens.add(token);
        return token;
    }

    public boolean isValid(String token) {
        return token != null && tokens.contains(token);
    }

    public void logout(String token) {
        tokens.remove(token);
    }
}
