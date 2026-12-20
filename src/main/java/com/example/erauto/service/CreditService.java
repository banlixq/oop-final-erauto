package com.example.erauto.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.example.erauto.model.Car;
import com.example.erauto.model.CreditRequest;
import com.example.erauto.model.Customer;
import com.example.erauto.model.Showroom;
import com.example.erauto.repository.CreditRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CreditService {
    private static final List<String> STATUSES = List.of("Предварительно одобрено", "Отказ", "Одобрено", "Отклонено");

    private final CreditRepository creditRepository;
    private final CarService carService;
    private final ShowroomService showroomService;
    private final NotificationService notificationService;
    private final CustomerService customerService;

    public CreditService(CreditRepository creditRepository, CarService carService,
                         ShowroomService showroomService, NotificationService notificationService, CustomerService customerService) {
        this.creditRepository = creditRepository;
        this.carService = carService;
        this.showroomService = showroomService;
        this.notificationService = notificationService;
        this.customerService = customerService;
    }

    public List<CreditRequest> getByCustomer(int customerId) {
        return creditRepository.findByCustomer(customerId);
    }

    public List<CreditRequest> getAll() {
        return creditRepository.findAll();
    }

    public CreditRequest getById(int id) {
        return creditRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заявка на кредит с id " + id + " не найдена"));
    }

    // counts the payment without saving, for the calculator on the site
    public CreditRequest calculate(CreditRequest r) {
        Car car = carService.getById(r.getCarId());
        int price = car.getPrice();

        if (r.getDownPayment() < price * 0.2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Первый взнос минимум 20%: $" + Math.round(price * 0.2));
        }
        if (r.getDownPayment() >= price) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Первый взнос должен быть меньше цены машины");
        }
        if (r.getMonths() < 6 || r.getMonths() > 60) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Срок кредита от 6 до 60 месяцев");
        }

        // bigger first payment = lower rate
        double rate;
        if (r.getDownPayment() >= price * 0.5) rate = 14;
        else if (r.getDownPayment() >= price * 0.3) rate = 16;
        else rate = 19;

        // annuity: the same payment every month
        double loan = price - r.getDownPayment();
        double m = rate / 100 / 12;
        double payment = loan * m / (1 - Math.pow(1 + m, -r.getMonths()));

        r.setCarName(car.getBrandName() + " " + car.getModel());
        r.setCarPrice(price);
        r.setRate(rate);
        r.setMonthlyPayment((int) Math.round(payment));

        // the bank says yes if the payment is not more than half of the income
        if (r.getMonthlyIncome() > 0 && r.getMonthlyPayment() <= r.getMonthlyIncome() / 2) {
            r.setStatus("Предварительно одобрено");
        } else {
            r.setStatus("Отказ");
        }
        return r;
    }

    // counts and saves the request
    public CreditRequest create(CreditRequest r, Customer customer) {
        r.setCustomerId(customer.getId());
        r.setClientName(customer.displayName());
        r.setPhone(customerService.phoneFor(customer, r.getPhone()));
        if (r.getClientName() == null || r.getClientName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Введите имя");
        }
        if (!PhoneCheck.isValid(r.getPhone())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Телефон в формате +996 XXX XXX XXX");
        }
        if (carService.getById(r.getCarId()).getSellerId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Это частное объявление: позвоните продавцу");
        }
        if (!"В наличии".equals(carService.getById(r.getCarId()).getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Эту машину уже нельзя купить");
        }
        if (r.getMonthlyIncome() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите доход в месяц");
        }
        calculate(r);
        int id = creditRepository.save(r);
        notificationService.send(customer.getId(), "Заявка №" + id + " на кредит " + r.getCarName() + " отправлена в банк. Предварительное решение: " +
                r.getStatus().toLowerCase() + ", платёж $" + r.getMonthlyPayment() + "/мес.");
        return getById(id);
    }

    @Transactional
    public CreditRequest changeStatus(int id, String status) {
        CreditRequest old = getById(id);
        if (status.equals("Одобрено") && "Продана".equals(carService.getById(old.getCarId()).getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Эта машина уже продана другому клиенту");
        }
        if (!STATUSES.contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неизвестный статус кредита");
        }
        creditRepository.updateStatus(id, status);

        // tell the customer the final decision of the bank
        CreditRequest r = getById(id);
        Car car = carService.getById(r.getCarId());
        Showroom showroom = showroomService.getById(car.getShowroomId());
        if (status.equals("Одобрено")) {
            carService.changeStatus(car.getId(), "Продана"); // the bank gave money -> the car is sold
            notificationService.send(r.getCustomerId(), "Кредит на " + r.getCarName() + " одобрен! Платёж $" + r.getMonthlyPayment() +
                    "/мес на " + r.getMonths() + " мес. Приходите в " + showroom.getName() + ", " + showroom.getAddress() +
                    " с паспортом и первым взносом $" + r.getDownPayment() + ", чтобы подписать договор и забрать машину.");
        } else if (status.equals("Отклонено")) {
            notificationService.send(r.getCustomerId(), "К сожалению, банк отклонил кредит на " + r.getCarName() +
                    ". Попробуйте увеличить первый взнос или купите за наличные. Вопросы: +996 703 111 361.");
        }
        return r;
    }

    public void delete(int id) {
        getById(id);
        creditRepository.delete(id);
    }
}
