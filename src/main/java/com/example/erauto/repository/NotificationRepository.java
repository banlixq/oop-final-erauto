package com.example.erauto.repository;

import com.example.erauto.model.Notification;

import java.util.List;

public interface NotificationRepository {
    List<Notification> findByCustomer(int customerId);
    void save(Notification notification);
    void markAllSeen(int customerId);
}
