package com.example.erauto.repository;

import com.example.erauto.model.Customer;

import java.util.Optional;

public interface CustomerRepository {
    Optional<Customer> findById(int id);
    Optional<Customer> findByLogin(String login);
    int save(Customer customer);
    void updateProfile(int id, Customer customer);
}
