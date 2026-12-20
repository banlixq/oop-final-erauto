package com.example.erauto.repository;

import com.example.erauto.model.Brand;

import java.util.List;
import java.util.Optional;

public interface BrandRepository {
    List<Brand> findAll();
    Optional<Brand> findById(int id);
    int save(Brand brand);
    void update(int id, Brand brand);
    void delete(int id);
    int countCars(int brandId);
}
