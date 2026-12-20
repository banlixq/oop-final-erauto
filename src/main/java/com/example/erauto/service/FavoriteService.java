package com.example.erauto.service;

import com.example.erauto.model.Car;
import com.example.erauto.repository.FavoriteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FavoriteService {
    private final FavoriteRepository favoriteRepository;
    private final CarService carService;

    public FavoriteService(FavoriteRepository favoriteRepository, CarService carService) {
        this.favoriteRepository = favoriteRepository;
        this.carService = carService;
    }

    public List<Car> getMine(int customerId) {
        return favoriteRepository.findCars(customerId);
    }

    public void add(int customerId, int carId) {
        carService.getById(carId); // 404 if there is no such car
        favoriteRepository.add(customerId, carId);
    }

    public void remove(int customerId, int carId) {
        favoriteRepository.remove(customerId, carId);
    }
}
