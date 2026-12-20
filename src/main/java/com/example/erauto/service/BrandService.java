package com.example.erauto.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.example.erauto.model.Brand;
import com.example.erauto.repository.BrandRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BrandService {
    private final BrandRepository brandRepository;

    public BrandService(BrandRepository brandRepository) {
        this.brandRepository = brandRepository;
    }

    public List<Brand> getAll() {
        return brandRepository.findAll();
    }

    public Brand getById(int id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Марка с id " + id + " не найдена"));
    }

    public Brand create(Brand brand) {
        validate(brand);
        int id = brandRepository.save(brand);
        return getById(id);
    }

    public Brand update(int id, Brand brand) {
        getById(id);
        validate(brand);
        brandRepository.update(id, brand);
        return getById(id);
    }

    public void delete(int id) {
        getById(id);
        if (brandRepository.countCars(id) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя удалить марку: у неё есть машины");
        }
        brandRepository.delete(id);
    }

    private void validate(Brand brand) {
        if (brand.getName() == null || brand.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Название марки не может быть пустым");
        }
        if (brand.getCountry() == null || brand.getCountry().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите страну марки");
        }
    }
}
