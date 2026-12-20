package com.example.erauto.repository;

import com.example.erauto.model.Car;
import com.example.erauto.model.CarFilter;
import com.example.erauto.model.CarPhoto;
import com.example.erauto.model.Feature;
import com.example.erauto.model.Showroom;

import java.util.List;
import java.util.Optional;

public interface CarRepository {
    List<Car> search(CarFilter filter);
    List<Showroom> showroomsFor(CarFilter filter);
    Optional<Car> findById(int id);
    List<Car> findSimilar(Car car);
    int save(Car car);
    void update(int id, Car car);
    void delete(int id);
    void updateStatus(int id, String status);
    List<Car> findBySeller(int sellerId);
    List<Car> findListings();

    // 1:N car_photo
    List<CarPhoto> findPhotos(int carId);
    void savePhotos(int carId, List<CarPhoto> photos);

    // N:M car_feature
    List<Feature> findAllFeatures();
    List<Feature> findFeatures(int carId);
    void saveFeatures(int carId, List<Integer> featureIds);
}
