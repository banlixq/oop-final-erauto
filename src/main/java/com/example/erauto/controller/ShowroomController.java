package com.example.erauto.controller;

import com.example.erauto.model.Showroom;
import com.example.erauto.service.ShowroomService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/showrooms")
public class ShowroomController {
    private final ShowroomService showroomService;

    public ShowroomController(ShowroomService showroomService) {
        this.showroomService = showroomService;
    }

    @GetMapping
    public List<Showroom> getAll() {
        return showroomService.getAll();
    }

    @GetMapping("/{id}")
    public Showroom getById(@PathVariable int id) {
        return showroomService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Showroom create(@RequestBody Showroom showroom) {
        return showroomService.create(showroom);
    }

    @PutMapping("/{id}")
    public Showroom update(@PathVariable int id, @RequestBody Showroom showroom) {
        return showroomService.update(id, showroom);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        showroomService.delete(id);
    }
}
