package com.example.erauto.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.example.erauto.model.Car;
import com.example.erauto.model.Customer;
import com.example.erauto.model.Showroom;
import com.example.erauto.model.TestDrive;
import com.example.erauto.repository.TestDriveRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TestDriveService {
    private static final List<String> STATUSES = List.of("Новая", "Подтверждена", "Проведена", "Отменена");

    private final TestDriveRepository testDriveRepository;
    private final CarService carService;
    private final ShowroomService showroomService;
    private final NotificationService notificationService;
    private final CustomerService customerService;

    public TestDriveService(TestDriveRepository testDriveRepository, CarService carService,
                            ShowroomService showroomService, NotificationService notificationService, CustomerService customerService) {
        this.testDriveRepository = testDriveRepository;
        this.carService = carService;
        this.showroomService = showroomService;
        this.notificationService = notificationService;
        this.customerService = customerService;
    }

    public List<TestDrive> getByCustomer(int customerId) {
        return testDriveRepository.findByCustomer(customerId);
    }

    public List<TestDrive> getAll() {
        return testDriveRepository.findAll();
    }

    public TestDrive getById(int id) {
        return testDriveRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заявка на тест-драйв с id " + id + " не найдена"));
    }

    public TestDrive create(TestDrive td, Customer customer) {
        td.setCustomerId(customer.getId());
        td.setClientName(customer.displayName());
        td.setPhone(customerService.phoneFor(customer, td.getPhone()));
        Car car = carService.getById(td.getCarId());
        if (car.getSellerId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Это частное объявление: позвоните продавцу");
        }
        if ("Продана".equals(car.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Эта машина уже продана");
        }
        if (td.getClientName() == null || td.getClientName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Введите имя");
        }
        if (!PhoneCheck.isValid(td.getPhone())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Телефон в формате +996 XXX XXX XXX");
        }
        if (td.getDriveDate() == null || td.getDriveDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Дата не может быть в прошлом");
        }
        if (testDriveRepository.countForCarOnDate(td.getCarId(), td.getDriveDate()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "На этот день тест-драйв этой машины уже занят, выберите другую дату");
        }
        if (td.getDriveTime() == null || !td.getDriveTime().matches("\\d{2}:\\d{2}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Выберите время");
        }
        td.setStatus("Новая");
        int id = testDriveRepository.save(td);
        notificationService.send(customer.getId(), "Заявка на тест-драйв " + car.getBrandName() + " " + car.getModel() + " на " +
                td.getDriveDate() + " в " + td.getDriveTime() + " принята. Мы позвоним, чтобы подтвердить.");
        return getById(id);
    }

    public TestDrive changeStatus(int id, String status) {
        getById(id);
        if (!STATUSES.contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Статус: Новая, Подтверждена, Проведена или Отменена");
        }
        testDriveRepository.updateStatus(id, status);

        // tell the customer what happened with the request
        TestDrive td = getById(id);
        Car car = carService.getById(td.getCarId());
        Showroom showroom = showroomService.getById(car.getShowroomId());
        switch (status) {
            case "Подтверждена" -> notificationService.send(td.getCustomerId(), "Тест-драйв " + td.getCarName() + " подтверждён: " +
                    td.getDriveDate() + " в " + td.getDriveTime() + ". Ждём вас в " + showroom.getName() + ", " + showroom.getAddress() + ". Не забудьте права.");
            case "Проведена" -> notificationService.send(td.getCustomerId(), "Спасибо, что приехали на тест-драйв " + td.getCarName() +
                    "! Если машина понравилась, её можно купить за наличные или в кредит на сайте.");
            case "Отменена" -> notificationService.send(td.getCustomerId(), "Тест-драйв " + td.getCarName() + " на " + td.getDriveDate() +
                    " отменён. Выберите другое время на сайте или позвоните +996 703 111 361.");
            default -> { }
        }
        return td;
    }

    public void delete(int id) {
        getById(id);
        testDriveRepository.delete(id);
    }
}
