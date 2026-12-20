package com.example.erauto.controller;

import com.example.erauto.model.TestDrive;
import com.example.erauto.service.CustomerService;
import com.example.erauto.service.TestDriveService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/test-drives")
public class TestDriveController {
    private final TestDriveService testDriveService;
    private final CustomerService customerService;

    public TestDriveController(TestDriveService testDriveService, CustomerService customerService) {
        this.testDriveService = testDriveService;
        this.customerService = customerService;
    }

    @GetMapping
    public List<TestDrive> getAll() {
        return testDriveService.getAll();
    }

    @GetMapping("/{id}")
    public TestDrive getById(@PathVariable int id) {
        return testDriveService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    // only a logged in customer can send a request (header X-User-Token)
    public TestDrive create(@RequestBody TestDrive testDrive, @RequestHeader(value = "X-User-Token", required = false) String token) {
        return testDriveService.create(testDrive, customerService.getByToken(token));
    }

    // /api/test-drives/1/status?value=Подтверждена
    @PutMapping("/{id}/status")
    public TestDrive changeStatus(@PathVariable int id, @RequestParam String value) {
        return testDriveService.changeStatus(id, value);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        testDriveService.delete(id);
    }
}
