package com.example.erauto.controller;

import com.example.erauto.model.Car;
import com.example.erauto.model.CarFilter;
import com.example.erauto.model.Feature;
import com.example.erauto.model.Showroom;
import com.example.erauto.service.CarService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {
    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }

    // /api/cars?brandId=1&priceFrom=10000&priceTo=40000&fuel=Гибрид
    // spring puts the query parameters into CarFilter
    @GetMapping
    public List<Car> search(CarFilter filter) {
        return carService.search(filter);
    }

    // showrooms that have cars for the same filter
    @GetMapping("/showrooms")
    public List<Showroom> showroomsFor(CarFilter filter) {
        return carService.showroomsFor(filter);
    }

    @GetMapping("/features")
    public List<Feature> features() {
        return carService.getAllFeatures();
    }

    @GetMapping("/{id}")
    public Car getById(@PathVariable int id) {
        return carService.getById(id);
    }

    @GetMapping("/{id}/similar")
    public List<Car> similar(@PathVariable int id) {
        return carService.getSimilar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Car create(@RequestBody Car car) {
        return carService.create(car);
    }

    @PutMapping("/{id}")
    public Car update(@PathVariable int id, @RequestBody Car car) {
        return carService.update(id, car);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        carService.delete(id);
    }

    // admin: private listings of customers (on check first)
    @GetMapping("/listings")
    public List<Car> listings() {
        return carService.getListings();
    }

    // admin: /api/cars/5/moderate?value=В наличии  (or Отклонено)
    @PutMapping("/{id}/moderate")
    public Car moderate(@PathVariable int id, @RequestParam String value) {
        return carService.moderate(id, value);
    }
}
