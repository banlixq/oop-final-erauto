package com.example.erauto.repository;

import com.example.erauto.model.TestDrive;

import java.util.List;
import java.util.Optional;

public interface TestDriveRepository {
    List<TestDrive> findAll();
    List<TestDrive> findByCustomer(int customerId);
    Optional<TestDrive> findById(int id);
    int save(TestDrive testDrive);
    int countForCarOnDate(int carId, java.time.LocalDate date);
    void updateStatus(int id, String status);
    void delete(int id);
}
