package com.example.erauto.service;

import com.example.erauto.model.Customer;
import com.example.erauto.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

// customer accounts: think of a login and password and the profile is created at once
@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final Map<String, Integer> tokens = new HashMap<>(); // token -> customer id

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public String register(String login, String password) {
        if (login == null || !login.matches("[A-Za-z0-9_.]{3,30}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Логин: от 3 до 30 латинских букв или цифр");
        }
        if (password == null || password.length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Пароль минимум 6 символов");
        }
        if (customerRepository.findByLogin(login).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Такой логин уже занят");
        }
        int id = customerRepository.save(new Customer(login, hash(password)));
        return newToken(id);
    }

    public String login(String login, String password) {
        Customer c = customerRepository.findByLogin(login == null ? "" : login)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неверный логин или пароль"));
        if (password == null || !c.getPassword().equals(hash(password))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неверный логин или пароль");
        }
        return newToken(c.getId());
    }

    public void logout(String token) {
        tokens.remove(token);
    }

    // who is logged in with this token, otherwise 401
    public Customer getByToken(String token) {
        Integer id = token == null ? null : tokens.get(token);
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Войдите в аккаунт, чтобы оставить заявку");
        }
        Customer c = customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Войдите в аккаунт, чтобы оставить заявку"));
        c.setPassword(null); // never send the password back
        return c;
    }

    // profile page: name, phone and avatar, all can be empty
    public Customer updateProfile(String token, Customer data) {
        Customer me = getByToken(token);
        String phone = data.getPhone() == null || data.getPhone().isBlank() ? null : data.getPhone();
        if (phone != null && !PhoneCheck.isValid(phone)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Телефон в формате +996 XXX XXX XXX");
        }
        String avatar = data.getAvatar();
        if (avatar != null && (!avatar.startsWith("data:image/") || avatar.length() > 400_000)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Аватар должен быть картинкой до 300 КБ");
        }
        me.setName(data.getName() == null ? null : data.getName().trim());
        me.setPhone(phone == null ? null : PhoneCheck.normalize(phone));
        me.setAvatar(avatar);
        customerRepository.updateProfile(me.getId(), me);
        return getByToken(token);
    }

    // phone for a request: from the profile, or the one typed in the form (then we save it to the profile)
    public String phoneFor(Customer c, String typedPhone) {
        if (c.getPhone() != null) {
            return c.getPhone();
        }
        if (!PhoneCheck.isValid(typedPhone)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Телефон в формате +996 XXX XXX XXX");
        }
        c.setPhone(PhoneCheck.normalize(typedPhone));
        customerRepository.updateProfile(c.getId(), c);
        return c.getPhone();
    }

    private String newToken(int customerId) {
        String token = UUID.randomUUID().toString();
        tokens.put(token, customerId);
        return token;
    }

    // we keep only the sha-256 hash of the password, not the password itself
    public static String hash(String password) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
