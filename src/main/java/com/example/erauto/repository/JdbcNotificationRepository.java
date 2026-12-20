package com.example.erauto.repository;

import com.example.erauto.model.Notification;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JdbcNotificationRepository implements NotificationRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcNotificationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // newest first
    @Override
    public List<Notification> findByCustomer(int customerId) {
        String sql = "SELECT * FROM notification WHERE customer_id = ? ORDER BY id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Notification.class), customerId);
    }

    @Override
    public void save(Notification n) {
        String sql = "INSERT INTO notification (customer_id, message) VALUES (?, ?)";
        jdbcTemplate.update(sql, n.getCustomerId(), n.getMessage());
    }

    @Override
    public void markAllSeen(int customerId) {
        String sql = "UPDATE notification SET seen = TRUE WHERE customer_id = ?";
        jdbcTemplate.update(sql, customerId);
    }
}
