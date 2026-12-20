package com.example.erauto.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.example.erauto.model.Car;
import com.example.erauto.model.Customer;
import com.example.erauto.model.Purchase;
import com.example.erauto.model.Showroom;
import com.example.erauto.repository.PurchaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PurchaseService {
    private static final List<String> STATUSES = List.of("Новая", "Подтверждена", "Оплачена", "Отменена");

    private final PurchaseRepository purchaseRepository;
    private final CarService carService;
    private final ShowroomService showroomService;
    private final NotificationService notificationService;
    private final CustomerService customerService;

    public PurchaseService(PurchaseRepository purchaseRepository, CarService carService,
                           ShowroomService showroomService, NotificationService notificationService, CustomerService customerService) {
        this.purchaseRepository = purchaseRepository;
        this.carService = carService;
        this.showroomService = showroomService;
        this.notificationService = notificationService;
        this.customerService = customerService;
    }

    public List<Purchase> getAll() {
        return purchaseRepository.findAll();
    }

    public List<Purchase> getByCustomer(int customerId) {
        return purchaseRepository.findByCustomer(customerId);
    }

    public Purchase getById(int id) {
        return purchaseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заявка на покупку с id " + id + " не найдена"));
    }

    public Purchase create(Purchase p, Customer customer) {
        Car car = carService.getById(p.getCarId());
        if (car.getSellerId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Это частное объявление: позвоните продавцу");
        }
        if (!"В наличии".equals(car.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Эту машину уже нельзя купить: " + car.getStatus().toLowerCase());
        }
        if (p.getVisitDate() == null || p.getVisitDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Дата не может быть в прошлом");
        }
        p.setCustomerId(customer.getId());
        p.setClientName(customer.displayName());
        p.setPhone(customerService.phoneFor(customer, p.getPhone()));
        p.setStatus("Новая");
        int id = purchaseRepository.save(p);
        notificationService.send(customer.getId(), "Заявка №" + id + " на покупку " + car.getBrandName() + " " + car.getModel() +
                " за наличные принята. Менеджер позвонит вам, чтобы подтвердить.");
        return getById(id);
    }

    // admin changes the status: the car status and the customer's notification change too
    @Transactional
    public Purchase changeStatus(int id, String status) {
        Purchase p = getById(id);
        if (!STATUSES.contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Статус: Новая, Подтверждена, Оплачена или Отменена");
        }
        purchaseRepository.updateStatus(id, status);

        Car car = carService.getById(p.getCarId());
        Showroom showroom = showroomService.getById(car.getShowroomId());
        String where = showroom.getName() + ", " + showroom.getAddress();
        switch (status) {
            case "Подтверждена" -> {
                carService.changeStatus(car.getId(), "Забронирована");
                notificationService.send(p.getCustomerId(), p.getCarName() + " забронирована за вами. Ждём вас " + p.getVisitDate() +
                        " в " + where + ". Возьмите паспорт и $" + car.getPrice() + " наличными.");
            }
            case "Оплачена" -> {
                carService.changeStatus(car.getId(), "Продана");
                notificationService.send(p.getCustomerId(), "Поздравляем с покупкой " + p.getCarName() + "! Оплата получена, машина ваша.");
            }
            case "Отменена" -> {
                carService.changeStatus(car.getId(), "В наличии");
                notificationService.send(p.getCustomerId(), "Заявка на покупку " + p.getCarName() + " отменена. Если это ошибка, позвоните +996 703 111 361.");
            }
            default -> { }
        }
        return getById(id);
    }

    public void delete(int id) {
        getById(id);
        purchaseRepository.delete(id);
    }
}
