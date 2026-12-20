package com.example.erauto.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

// cash purchase: the customer comes to the showroom and pays
public class Purchase {
    private int id;
    private int carId;
    private Integer customerId;
    private String clientName;
    private String phone;
    private LocalDate visitDate;
    private String status;
    private LocalDateTime createdAt;

    private String carName; // from JOIN car and brand
    private int carPrice; // price of the car

    public Purchase() {
    }

    public Purchase(int carId, String clientName, String phone, LocalDate visitDate, String status) {
        this.carId = carId;
        this.clientName = clientName;
        this.phone = phone;
        this.visitDate = visitDate;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCarId() { return carId; }
    public void setCarId(int carId) { this.carId = carId; }

    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public LocalDate getVisitDate() { return visitDate; }
    public void setVisitDate(LocalDate visitDate) { this.visitDate = visitDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getCarName() { return carName; }
    public void setCarName(String carName) { this.carName = carName; }

    public int getCarPrice() { return carPrice; }
    public void setCarPrice(int carPrice) { this.carPrice = carPrice; }

    // two objects are equal if they have the same id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Purchase)) return false;
        Purchase other = (Purchase) o;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Purchase{" + "id=" + id + ", carId=" + carId + ", clientName='" + clientName + '\'' +
                ", visitDate=" + visitDate + ", status='" + status + '\'' + "}";
    }
}
