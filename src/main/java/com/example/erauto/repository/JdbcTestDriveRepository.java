package com.example.erauto.repository;

import com.example.erauto.model.TestDrive;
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
public class JdbcTestDriveRepository implements TestDriveRepository {
    private final JdbcTemplate jdbcTemplate;

    // request + car name from JOIN
    private static final String SELECT_TD =
            "SELECT t.*, CONCAT(b.name, ' ', c.model) AS car_name FROM test_drive t " +
            "JOIN car c ON t.car_id = c.id JOIN brand b ON c.brand_id = b.id ";

    public JdbcTestDriveRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<TestDrive> findAll() {
        String sql = SELECT_TD + "ORDER BY t.id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(TestDrive.class));
    }

    // requests of one customer, for "my account"
    @Override
    public List<TestDrive> findByCustomer(int customerId) {
        String sql = SELECT_TD + "WHERE t.customer_id = ? ORDER BY t.id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(TestDrive.class), customerId);
    }

    @Override
    public Optional<TestDrive> findById(int id) {
        String sql = SELECT_TD + "WHERE t.id = ?";
        List<TestDrive> list = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(TestDrive.class), id);
        return list.stream().findFirst();
    }

    @Override
    public int save(TestDrive t) {
        String sql = "INSERT INTO test_drive (car_id, client_name, phone, drive_date, drive_time, status, customer_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"});
            ps.setInt(1, t.getCarId());
            ps.setString(2, t.getClientName());
            ps.setString(3, t.getPhone());
            ps.setDate(4, Date.valueOf(t.getDriveDate()));
            ps.setString(5, t.getDriveTime());
            ps.setString(6, t.getStatus());
            ps.setObject(7, t.getCustomerId());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().intValue();
    }

    @Override
    public void updateStatus(int id, String status) {
        String sql = "UPDATE test_drive SET status = ? WHERE id = ?";
        jdbcTemplate.update(sql, status, id);
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM test_drive WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    // how many active test drives this car already has on this day
    @Override
    public int countForCarOnDate(int carId, java.time.LocalDate date) {
        String sql = "SELECT COUNT(*) FROM test_drive WHERE car_id = ? AND drive_date = ? AND status <> 'Отменена'";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, carId, Date.valueOf(date));
        return count == null ? 0 : count;
    }
}
