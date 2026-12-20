package com.example.erauto.controller;

import com.example.erauto.model.Purchase;
import com.example.erauto.service.CustomerService;
import com.example.erauto.service.PurchaseService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {
    private final PurchaseService purchaseService;
    private final CustomerService customerService;

    public PurchaseController(PurchaseService purchaseService, CustomerService customerService) {
        this.purchaseService = purchaseService;
        this.customerService = customerService;
    }

    @GetMapping
    public List<Purchase> getAll() {
        return purchaseService.getAll();
    }

    @GetMapping("/{id}")
    public Purchase getById(@PathVariable int id) {
        return purchaseService.getById(id);
    }

    // only a logged in customer can buy (header X-User-Token)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Purchase create(@RequestBody Purchase purchase, @RequestHeader(value = "X-User-Token", required = false) String token) {
        return purchaseService.create(purchase, customerService.getByToken(token));
    }

    // /api/purchases/1/status?value=Оплачена
    @PutMapping("/{id}/status")
    public Purchase changeStatus(@PathVariable int id, @RequestParam String value) {
        return purchaseService.changeStatus(id, value);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        purchaseService.delete(id);
    }
}
