package com.example.erauto.repository;

import com.example.erauto.model.CreditRequest;

import java.util.List;
import java.util.Optional;

public interface CreditRepository {
    List<CreditRequest> findAll();
    List<CreditRequest> findByCustomer(int customerId);
    Optional<CreditRequest> findById(int id);
    int save(CreditRequest credit);
    void updateStatus(int id, String status);
    void delete(int id);
}
