package com.example.erauto.service;

import com.example.erauto.model.Notification;
import com.example.erauto.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    // old demo requests have no customer, then we send nothing
    public void send(Integer customerId, String message) {
        if (customerId != null) {
            notificationRepository.save(new Notification(customerId, message));
        }
    }

    public List<Notification> getMine(int customerId) {
        return notificationRepository.findByCustomer(customerId);
    }

    public void markAllSeen(int customerId) {
        notificationRepository.markAllSeen(customerId);
    }
}
