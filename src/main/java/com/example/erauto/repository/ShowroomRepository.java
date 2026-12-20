package com.example.erauto.repository;

import com.example.erauto.model.Brand;
import com.example.erauto.model.Showroom;

import java.util.List;
import java.util.Optional;

public interface ShowroomRepository {
    List<Showroom> findAll();
    Optional<Showroom> findById(int id);
    int save(Showroom showroom);
    void update(int id, Showroom showroom);
    void delete(int id);
    int countCars(int showroomId);

    // N:M showroom_brand
    List<Brand> findBrands(int showroomId);
    void saveBrands(int showroomId, List<Integer> brandIds);
    boolean sellsBrand(int showroomId, int brandId);
}
