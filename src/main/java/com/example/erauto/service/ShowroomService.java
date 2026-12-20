package com.example.erauto.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.example.erauto.model.Showroom;
import com.example.erauto.repository.ShowroomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ShowroomService {
    private final ShowroomRepository showroomRepository;

    public ShowroomService(ShowroomRepository showroomRepository) {
        this.showroomRepository = showroomRepository;
    }

    // every showroom gets its brands from the N:M table
    public List<Showroom> getAll() {
        List<Showroom> list = showroomRepository.findAll();
        for (Showroom s : list) {
            s.setBrands(showroomRepository.findBrands(s.getId()));
        }
        return list;
    }

    public Showroom getById(int id) {
        Showroom s = showroomRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Автосалон с id " + id + " не найден"));
        s.setBrands(showroomRepository.findBrands(id));
        s.setCarCount(showroomRepository.countCars(id));
        return s;
    }

    @Transactional
    public Showroom create(Showroom showroom) {
        validate(showroom);
        int id = showroomRepository.save(showroom);
        showroomRepository.saveBrands(id, showroom.getBrandIds());
        return getById(id);
    }

    @Transactional
    public Showroom update(int id, Showroom showroom) {
        getById(id);
        validate(showroom);
        showroomRepository.update(id, showroom);
        showroomRepository.saveBrands(id, showroom.getBrandIds());
        return getById(id);
    }

    public void delete(int id) {
        getById(id);
        if (showroomRepository.countCars(id) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя удалить салон: в нём есть машины");
        }
        showroomRepository.delete(id);
    }

    private void validate(Showroom s) {
        if (s.getName() == null || s.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Название салона не может быть пустым");
        }
        if (s.getAddress() == null || s.getAddress().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите адрес салона");
        }
        if (s.getPhone() == null || s.getPhone().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите телефон салона");
        }
        if (s.getHours() == null || s.getHours().isBlank()) {
            s.setHours("9:00–20:00");
        }
        // Bishkek is around lat 42.8, lng 74.6
        if (s.getLat() < 42.6 || s.getLat() > 43.0 || s.getLng() < 74.3 || s.getLng() > 74.9) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Точка салона должна быть в Бишкеке");
        }
        if (s.getBrandIds().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Выберите хотя бы одну марку");
        }
    }
}
