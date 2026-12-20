package com.example.erauto.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

// test drive request
public class TestDrive {
    private int id;
    private int carId;
    private Integer customerId; // who sent it, null for old demo rows
    private String clientName;
    private String phone;
    private LocalDate driveDate;
    private String driveTime;
    private String status;
    private LocalDateTime createdAt;

    private String carName; // from JOIN car and brand

    public TestDrive() {
    }

    public TestDrive(int carId, String clientName, String phone, LocalDate driveDate, String driveTime, String status) {
        this.carId = carId;
        this.clientName = clientName;
        this.phone = phone;
        this.driveDate = driveDate;
        this.driveTime = driveTime;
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

    public LocalDate getDriveDate() { return driveDate; }
    public void setDriveDate(LocalDate driveDate) { this.driveDate = driveDate; }

    public String getDriveTime() { return driveTime; }
    public void setDriveTime(String driveTime) { this.driveTime = driveTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getCarName() { return carName; }
    public void setCarName(String carName) { this.carName = carName; }

    // two objects are equal if they have the same id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TestDrive)) return false;
        TestDrive other = (TestDrive) o;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "TestDrive{" + "id=" + id +
                ", carId=" + carId +
                ", clientName='" + clientName + '\'' +
                ", driveDate=" + driveDate +
                ", status='" + status + '\'' + "}";
    }
}
