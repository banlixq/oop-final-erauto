package com.example.erauto.repository;

import com.example.erauto.model.Purchase;

import java.util.List;
import java.util.Optional;

public interface PurchaseRepository {
    List<Purchase> findAll();
    List<Purchase> findByCustomer(int customerId);
    Optional<Purchase> findById(int id);
    int save(Purchase purchase);
    void updateStatus(int id, String status);
    void delete(int id);
}
