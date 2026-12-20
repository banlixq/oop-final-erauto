package com.example.erauto.config;

import com.example.erauto.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

// runs before every /api request: admin actions need the header X-Admin-Token
@Component
public class AdminInterceptor implements HandlerInterceptor {
    private final AuthService authService;

    public AdminInterceptor(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!onlyForAdmin(request.getMethod(), request.getRequestURI())) {
            return true;
        }
        if (authService.isValid(request.getHeader("X-Admin-Token"))) {
            return true;
        }
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"message\":\"Нужно войти как администратор\"}");
        return false;
    }

    // what customers can do without login: look at cars, book a test drive, send a credit request
    private boolean onlyForAdmin(String method, String url) {
        // login pages and the customer's account are not for admin
        if (url.startsWith("/api/admin") || url.startsWith("/api/account")) return false;
        // customers can send requests (they need their own login, it is checked in the controller)
        boolean customerPost = method.equals("POST") && (url.equals("/api/test-drives") || url.equals("/api/credits")
                || url.equals("/api/credits/calculate") || url.equals("/api/purchases"));
        if (customerPost) return false;
        // list of private listings is for admin only
        if (url.startsWith("/api/cars/listings")) return true;
        // all requests lists are for admin only
        if (url.startsWith("/api/test-drives") || url.startsWith("/api/credits") || url.startsWith("/api/purchases")) return true;
        // cars, brands, showrooms: reading is open, changing is for admin
        return !method.equals("GET");
    }
}
