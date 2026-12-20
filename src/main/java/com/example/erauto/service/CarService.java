package com.example.erauto.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.example.erauto.model.Car;
import com.example.erauto.model.CarFilter;
import com.example.erauto.model.CarPhoto;
import com.example.erauto.model.Customer;
import com.example.erauto.model.Feature;
import com.example.erauto.model.Showroom;
import com.example.erauto.repository.BrandRepository;
import com.example.erauto.repository.CarRepository;
import com.example.erauto.repository.ShowroomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class CarService {
    private static final List<String> FUELS = List.of("Бензин", "Дизель", "Гибрид", "Газ");
    private static final List<String> STATUSES = List.of("В наличии", "Забронирована", "Продана", "На проверке", "Отклонено");

    private final CarRepository carRepository;
    private final BrandRepository brandRepository;
    private final ShowroomRepository showroomRepository;
    private final NotificationService notificationService;

    public CarService(CarRepository carRepository, BrandRepository brandRepository, ShowroomRepository showroomRepository,
                      NotificationService notificationService) {
        this.carRepository = carRepository;
        this.brandRepository = brandRepository;
        this.showroomRepository = showroomRepository;
        this.notificationService = notificationService;
    }

    public List<Car> search(CarFilter filter) {
        return carRepository.search(filter);
    }

    public List<Showroom> showroomsFor(CarFilter filter) {
        return carRepository.showroomsFor(filter);
    }

    // one car with all photos and options
    public Car getById(int id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Машина с id " + id + " не найдена"));
        car.setPhotos(carRepository.findPhotos(id));
        car.setFeatures(carRepository.findFeatures(id));
        return car;
    }

    public List<Car> getSimilar(int id) {
        return carRepository.findSimilar(getById(id));
    }

    public List<Feature> getAllFeatures() {
        return carRepository.findAllFeatures();
    }

    // @Transactional: car, photos and options are saved together or not at all
    @Transactional
    public Car create(Car car) {
        validate(car);
        int id = carRepository.save(car);
        carRepository.savePhotos(id, car.getPhotos());
        carRepository.saveFeatures(id, car.getFeatureIds());
        return getById(id);
    }

    @Transactional
    public Car update(int id, Car car) {
        Car old = getById(id);
        car.setSellerId(old.getSellerId()); // a private listing stays private
        if (old.getSellerId() != null) car.setShowroomId(null);
        validate(car);
        carRepository.update(id, car);
        carRepository.savePhotos(id, car.getPhotos());
        carRepository.saveFeatures(id, car.getFeatureIds());
        return getById(id);
    }

    public void delete(int id) {
        getById(id);
        carRepository.delete(id);
    }

    private void validate(Car car) {
        int nextYear = LocalDate.now().getYear() + 1;
        if (car.getModel() == null || car.getModel().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Модель не может быть пустой");
        }
        if (car.getPrice() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Цена должна быть больше 0");
        }
        // manager phone is not required, but if it is written it must look like a phone
        if (car.getPhone() != null && !car.getPhone().isBlank() && !PhoneCheck.isValid(car.getPhone())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Телефон в формате +996 XXX XXX XXX");
        }
        if (car.getReleaseYear() < 1990 || car.getReleaseYear() > nextYear) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Год должен быть от 1990 до " + nextYear);
        }
        if (car.getMileage() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Пробег не может быть меньше 0");
        }
        if (car.getEngineVolume() < 0.6 || car.getEngineVolume() > 8.0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Объём двигателя должен быть от 0.6 до 8.0 л");
        }
        if (!FUELS.contains(car.getFuel())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Топливо: Бензин, Дизель, Гибрид или Газ");
        }
        if (car.getStatus() == null || car.getStatus().isBlank()) {
            car.setStatus("В наличии");
        }
        if (!STATUSES.contains(car.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Статус: В наличии, Забронирована или Продана");
        }
        if (brandRepository.findById(car.getBrandId()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Марка с id " + car.getBrandId() + " не найдена");
        }
        if (car.getSellerId() != null) {
            return; // private listing: no showroom
        }
        if (car.getShowroomId() == null || showroomRepository.findById(car.getShowroomId()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Автосалон с id " + car.getShowroomId() + " не найден");
        }
        // N:M rule: the showroom must sell this brand
        if (!showroomRepository.sellsBrand(car.getShowroomId(), car.getBrandId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Этот автосалон не продаёт эту марку");
        }
    }

    public void changeStatus(int id, String status) {
        getById(id);
        if (!STATUSES.contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неизвестный статус машины");
        }
        carRepository.updateStatus(id, status);
    }

    // ---------- private listings of customers ----------

    // the customer sells his own car: it waits for the admin check
    @Transactional
    public Car createListing(Car car, Customer seller) {
        if (seller.getPhone() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Добавьте номер телефона в профиле, чтобы покупатели могли позвонить");
        }
        List<CarPhoto> photos = car.getPhotos();
        if (photos == null || photos.isEmpty() || photos.size() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Добавьте от 1 до 10 фото");
        }
        for (CarPhoto p : photos) {
            if (p.getUrl() == null || !p.getUrl().startsWith("data:image/") || p.getUrl().length() > 700_000) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Фото должно быть картинкой до 500 КБ");
            }
        }
        car.setSellerId(seller.getId());
        car.setShowroomId(null);
        car.setStatus("На проверке");
        validate(car);
        int id = carRepository.save(car);
        carRepository.savePhotos(id, photos);
        carRepository.saveFeatures(id, car.getFeatureIds());
        notificationService.send(seller.getId(), "Объявление " + brandRepository.findById(car.getBrandId()).get().getName() + " " +
                car.getModel() + " отправлено на проверку. Обычно это занимает до одного дня.");
        return getById(id);
    }

    public List<Car> getBySeller(int sellerId) {
        return carRepository.findBySeller(sellerId);
    }

    public List<Car> getListings() {
        return carRepository.findListings();
    }

    // the seller can delete only his own listing
    public void deleteListing(int id, Customer seller) {
        Car car = getById(id);
        if (car.getSellerId() == null || car.getSellerId() != seller.getId()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Это не ваше объявление");
        }
        carRepository.delete(id);
    }

    // admin: publish ("В наличии") or reject ("Отклонено"), the seller gets a notification
    public Car moderate(int id, String status) {
        Car car = getById(id);
        if (car.getSellerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Это машина автосалона, а не объявление");
        }
        if (!status.equals("В наличии") && !status.equals("Отклонено")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Статус: В наличии или Отклонено");
        }
        carRepository.updateStatus(id, status);
        String name = car.getBrandName() + " " + car.getModel();
        if (status.equals("В наличии")) {
            notificationService.send(car.getSellerId(), "Ваше объявление " + name + " опубликовано! Покупатели видят его в каталоге и могут вам позвонить.");
        } else {
            notificationService.send(car.getSellerId(), "Объявление " + name + " не прошло проверку. Проверьте фото и описание и подайте снова.");
        }
        return getById(id);
    }
}
