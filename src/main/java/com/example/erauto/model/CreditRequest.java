package com.example.erauto.model;

import java.time.LocalDateTime;
import java.util.Objects;

// credit request, the payment is counted in CreditService
public class CreditRequest {
    private int id;
    private int carId;
    private Integer customerId; // who sent it, null for old demo rows
    private String clientName;
    private String phone;
    private int monthlyIncome;
    private int downPayment;
    private int months;
    private double rate;
    private int monthlyPayment;
    private String status;
    private LocalDateTime createdAt;

    private String carName; // from JOIN car and brand
    private int carPrice; // price of the car

    public CreditRequest() {
    }

    public CreditRequest(int carId, String clientName, String phone, int monthlyIncome, int downPayment, int months, double rate, int monthlyPayment, String status) {
        this.carId = carId;
        this.clientName = clientName;
        this.phone = phone;
        this.monthlyIncome = monthlyIncome;
        this.downPayment = downPayment;
        this.months = months;
        this.rate = rate;
        this.monthlyPayment = monthlyPayment;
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

    public int getMonthlyIncome() { return monthlyIncome; }
    public void setMonthlyIncome(int monthlyIncome) { this.monthlyIncome = monthlyIncome; }

    public int getDownPayment() { return downPayment; }
    public void setDownPayment(int downPayment) { this.downPayment = downPayment; }

    public int getMonths() { return months; }
    public void setMonths(int months) { this.months = months; }

    public double getRate() { return rate; }
    public void setRate(double rate) { this.rate = rate; }

    public int getMonthlyPayment() { return monthlyPayment; }
    public void setMonthlyPayment(int monthlyPayment) { this.monthlyPayment = monthlyPayment; }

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
        if (!(o instanceof CreditRequest)) return false;
        CreditRequest other = (CreditRequest) o;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "CreditRequest{" + "id=" + id +
                ", carId=" + carId +
                ", clientName='" + clientName + '\'' +
                ", monthlyPayment=" + monthlyPayment +
                ", status='" + status + '\'' + "}";
    }
}
