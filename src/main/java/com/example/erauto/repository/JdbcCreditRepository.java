package com.example.erauto.repository;

import com.example.erauto.model.CreditRequest;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcCreditRepository implements CreditRepository {
    private final JdbcTemplate jdbcTemplate;

    // request + car name and price from JOIN
    private static final String SELECT_CREDIT =
            "SELECT r.*, CONCAT(b.name, ' ', c.model) AS car_name, c.price AS car_price FROM credit_request r " +
            "JOIN car c ON r.car_id = c.id JOIN brand b ON c.brand_id = b.id ";

    public JdbcCreditRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<CreditRequest> findAll() {
        String sql = SELECT_CREDIT + "ORDER BY r.id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(CreditRequest.class));
    }

    // requests of one customer, for "my account"
    @Override
    public List<CreditRequest> findByCustomer(int customerId) {
        String sql = SELECT_CREDIT + "WHERE r.customer_id = ? ORDER BY r.id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(CreditRequest.class), customerId);
    }

    @Override
    public Optional<CreditRequest> findById(int id) {
        String sql = SELECT_CREDIT + "WHERE r.id = ?";
        List<CreditRequest> list = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(CreditRequest.class), id);
        return list.stream().findFirst();
    }

    @Override
    public int save(CreditRequest r) {
        String sql = "INSERT INTO credit_request (car_id, client_name, phone, monthly_income, down_payment, months, rate, " +
                "monthly_payment, status, customer_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"});
            ps.setInt(1, r.getCarId());
            ps.setString(2, r.getClientName());
            ps.setString(3, r.getPhone());
            ps.setInt(4, r.getMonthlyIncome());
            ps.setInt(5, r.getDownPayment());
            ps.setInt(6, r.getMonths());
            ps.setDouble(7, r.getRate());
            ps.setInt(8, r.getMonthlyPayment());
            ps.setString(9, r.getStatus());
            ps.setObject(10, r.getCustomerId());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().intValue();
    }

    @Override
    public void updateStatus(int id, String status) {
        String sql = "UPDATE credit_request SET status = ? WHERE id = ?";
        jdbcTemplate.update(sql, status, id);
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM credit_request WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}
