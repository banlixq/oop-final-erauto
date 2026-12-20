package com.example.erauto.repository;

import com.example.erauto.model.Customer;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcCustomerRepository implements CustomerRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcCustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Customer> findById(int id) {
        String sql = "SELECT * FROM customer WHERE id = ?";
        List<Customer> list = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Customer.class), id);
        return list.stream().findFirst();
    }

    @Override
    public Optional<Customer> findByLogin(String login) {
        String sql = "SELECT * FROM customer WHERE LOWER(login) = LOWER(?)";
        List<Customer> list = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Customer.class), login);
        return list.stream().findFirst();
    }

    @Override
    public int save(Customer c) {
        String sql = "INSERT INTO customer (login, password) VALUES (?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, c.getLogin());
            ps.setString(2, c.getPassword());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().intValue();
    }

    // name, phone and avatar from the profile page
    @Override
    public void updateProfile(int id, Customer c) {
        String sql = "UPDATE customer SET name = ?, phone = ?, avatar = ? WHERE id = ?";
        jdbcTemplate.update(sql, c.getName(), c.getPhone(), c.getAvatar(), id);
    }
}
