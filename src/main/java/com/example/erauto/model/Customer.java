package com.example.erauto.model;

import java.time.LocalDateTime;
import java.util.Objects;

// customer account, password is kept as sha-256 hash
public class Customer {
    private int id;
    private String login;
    private String password;
    private String name; // can be empty until the customer fills the profile
    private String phone;
    private String avatar; // small picture as text "data:image/jpeg;base64,..." 
    private LocalDateTime createdAt;

    public Customer() {
    }

    public Customer(String login, String password) {
        this.login = login;
        this.password = password;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    // name for requests: the name from the profile or the login
    public String displayName() { return name == null || name.isBlank() ? login : name; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // two objects are equal if they have the same id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer)) return false;
        Customer other = (Customer) o;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // no password in toString
    @Override
    public String toString() {
        return "Customer{" + "id=" + id + ", login='" + login + '\'' + ", name='" + name + '\'' + ", phone='" + phone + '\'' + "}";
    }
}
