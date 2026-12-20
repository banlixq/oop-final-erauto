package com.example.erauto.model;

import java.time.LocalDateTime;
import java.util.Objects;

// message for a customer: "your credit is approved"
public class Notification {
    private int id;
    private int customerId;
    private String message;
    private boolean seen;
    private LocalDateTime createdAt;

    public Notification() {
    }

    public Notification(int customerId, String message) {
        this.customerId = customerId;
        this.message = message;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isSeen() { return seen; }
    public void setSeen(boolean seen) { this.seen = seen; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // two objects are equal if they have the same id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Notification)) return false;
        Notification other = (Notification) o;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Notification{" + "id=" + id + ", customerId=" + customerId + ", message='" + message + '\'' + ", seen=" + seen + "}";
    }
}
