package com.example.erauto.repository;

import com.example.erauto.model.Car;

import java.util.List;

public interface FavoriteRepository {
    List<Car> findCars(int customerId);
    void add(int customerId, int carId);
    void remove(int customerId, int carId);
}
