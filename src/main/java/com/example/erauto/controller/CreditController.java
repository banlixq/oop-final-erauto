package com.example.erauto.controller;

import com.example.erauto.model.CreditRequest;
import com.example.erauto.service.CustomerService;
import com.example.erauto.service.CreditService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/credits")
public class CreditController {
    private final CreditService creditService;
    private final CustomerService customerService;

    public CreditController(CreditService creditService, CustomerService customerService) {
        this.creditService = creditService;
        this.customerService = customerService;
    }

    @GetMapping
    public List<CreditRequest> getAll() {
        return creditService.getAll();
    }

    @GetMapping("/{id}")
    public CreditRequest getById(@PathVariable int id) {
        return creditService.getById(id);
    }

    // calculator: counts the payment, saves nothing
    @PostMapping("/calculate")
    public CreditRequest calculate(@RequestBody CreditRequest request) {
        return creditService.calculate(request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    // only a logged in customer can send a request (header X-User-Token)
    public CreditRequest create(@RequestBody CreditRequest request, @RequestHeader(value = "X-User-Token", required = false) String token) {
        return creditService.create(request, customerService.getByToken(token));
    }

    // /api/credits/1/status?value=Одобрено
    @PutMapping("/{id}/status")
    public CreditRequest changeStatus(@PathVariable int id, @RequestParam String value) {
        return creditService.changeStatus(id, value);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        creditService.delete(id);
    }
}
