package com.example.erauto.repository;

import com.example.erauto.model.Purchase;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcPurchaseRepository implements PurchaseRepository {
    private final JdbcTemplate jdbcTemplate;

    // purchase + car name and price from JOIN
    private static final String SELECT_PURCHASE =
            "SELECT p.*, CONCAT(b.name, ' ', c.model) AS car_name, c.price AS car_price FROM purchase p " +
            "JOIN car c ON p.car_id = c.id JOIN brand b ON c.brand_id = b.id ";

    public JdbcPurchaseRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Purchase> findAll() {
        String sql = SELECT_PURCHASE + "ORDER BY p.id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Purchase.class));
    }

    @Override
    public List<Purchase> findByCustomer(int customerId) {
        String sql = SELECT_PURCHASE + "WHERE p.customer_id = ? ORDER BY p.id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Purchase.class), customerId);
    }

    @Override
    public Optional<Purchase> findById(int id) {
        String sql = SELECT_PURCHASE + "WHERE p.id = ?";
        List<Purchase> list = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Purchase.class), id);
        return list.stream().findFirst();
    }

    @Override
    public int save(Purchase p) {
        String sql = "INSERT INTO purchase (car_id, customer_id, client_name, phone, visit_date, status) VALUES (?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"});
            ps.setInt(1, p.getCarId());
            ps.setObject(2, p.getCustomerId());
            ps.setString(3, p.getClientName());
            ps.setString(4, p.getPhone());
            ps.setDate(5, Date.valueOf(p.getVisitDate()));
            ps.setString(6, p.getStatus());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().intValue();
    }

    @Override
    public void updateStatus(int id, String status) {
        String sql = "UPDATE purchase SET status = ? WHERE id = ?";
        jdbcTemplate.update(sql, status, id);
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM purchase WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}
