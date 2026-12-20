package com.example.erauto.controller;

import com.example.erauto.model.Car;
import com.example.erauto.model.Customer;
import com.example.erauto.model.Notification;
import com.example.erauto.service.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// customer account: register, login, my requests, my notifications
@RestController
@RequestMapping("/api/account")
public class AccountController {
    private final CustomerService customerService;
    private final NotificationService notificationService;
    private final TestDriveService testDriveService;
    private final CreditService creditService;
    private final PurchaseService purchaseService;
    private final FavoriteService favoriteService;
    private final AuthService authService;
    private final CarService carService;

    public AccountController(CustomerService customerService, NotificationService notificationService, TestDriveService testDriveService,
                             CreditService creditService, PurchaseService purchaseService, FavoriteService favoriteService, AuthService authService, CarService carService) {
        this.customerService = customerService;
        this.notificationService = notificationService;
        this.testDriveService = testDriveService;
        this.creditService = creditService;
        this.purchaseService = purchaseService;
        this.favoriteService = favoriteService;
        this.authService = authService;
        this.carService = carService;
    }

    // body: {"login": "...", "password": "..."} -> {"token": "...", "role": "user"}
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@RequestBody Map<String, String> body) {
        return Map.of("token", customerService.register(body.get("login"), body.get("password")), "role", "user");
    }

    // one form for everybody: adminerhan gets the admin token, others the customer token
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> body) {
        String login = body.get("login");
        String password = body.get("password");
        if (authService.isAdmin(login, password)) {
            return Map.of("token", authService.login(login, password), "role", "admin");
        }
        return Map.of("token", customerService.login(login, password), "role", "user");
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestHeader(value = "X-User-Token", required = false) String token) {
        customerService.logout(token);
    }

    @GetMapping("/me")
    public Customer me(@RequestHeader(value = "X-User-Token", required = false) String token) {
        return customerService.getByToken(token);
    }

    // profile: name, phone, avatar
    @PutMapping("/me")
    public Customer updateMe(@RequestBody Customer data, @RequestHeader(value = "X-User-Token", required = false) String token) {
        return customerService.updateProfile(token, data);
    }

    @GetMapping("/favorites")
    public List<Car> favorites(@RequestHeader(value = "X-User-Token", required = false) String token) {
        return favoriteService.getMine(customerService.getByToken(token).getId());
    }

    @PostMapping("/favorites/{carId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addFavorite(@PathVariable int carId, @RequestHeader(value = "X-User-Token", required = false) String token) {
        favoriteService.add(customerService.getByToken(token).getId(), carId);
    }

    @DeleteMapping("/favorites/{carId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFavorite(@PathVariable int carId, @RequestHeader(value = "X-User-Token", required = false) String token) {
        favoriteService.remove(customerService.getByToken(token).getId(), carId);
    }

    // ---------- my listings: the customer sells his own car ----------
    @GetMapping("/cars")
    public List<Car> myCars(@RequestHeader(value = "X-User-Token", required = false) String token) {
        return carService.getBySeller(customerService.getByToken(token).getId());
    }

    @PostMapping("/cars")
    @ResponseStatus(HttpStatus.CREATED)
    public Car addCar(@RequestBody Car car, @RequestHeader(value = "X-User-Token", required = false) String token) {
        return carService.createListing(car, customerService.getByToken(token));
    }

    @DeleteMapping("/cars/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCar(@PathVariable int id, @RequestHeader(value = "X-User-Token", required = false) String token) {
        carService.deleteListing(id, customerService.getByToken(token));
    }

    // all requests of the customer in one answer
    @GetMapping("/requests")
    public Map<String, Object> myRequests(@RequestHeader(value = "X-User-Token", required = false) String token) {
        int id = customerService.getByToken(token).getId();
        return Map.of("testDrives", testDriveService.getByCustomer(id),
                "credits", creditService.getByCustomer(id),
                "purchases", purchaseService.getByCustomer(id));
    }

    @GetMapping("/notifications")
    public List<Notification> notifications(@RequestHeader(value = "X-User-Token", required = false) String token) {
        return notificationService.getMine(customerService.getByToken(token).getId());
    }

    @PutMapping("/notifications/seen")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markSeen(@RequestHeader(value = "X-User-Token", required = false) String token) {
        notificationService.markAllSeen(customerService.getByToken(token).getId());
    }
}
