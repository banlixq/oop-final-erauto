package com.example.erauto.repository;

import com.example.erauto.model.Car;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JdbcFavoriteRepository implements FavoriteRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcFavoriteRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // favorite cars with brand, showroom and first photo, like in the catalog
    @Override
    public List<Car> findCars(int customerId) {
        String sql = "SELECT c.*, b.name AS brand_name, s.name AS showroom_name, " +
                "(SELECT p.url FROM car_photo p WHERE p.car_id = c.id ORDER BY p.sort_order LIMIT 1) AS main_photo " +
                "FROM favorite f JOIN car c ON f.car_id = c.id JOIN brand b ON c.brand_id = b.id JOIN showroom s ON c.showroom_id = s.id " +
                "WHERE f.customer_id = ? ORDER BY c.id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Car.class), customerId);
    }

    // insert only if this pair is not there yet
    @Override
    public void add(int customerId, int carId) {
        String sql = "INSERT INTO favorite (customer_id, car_id) SELECT ?, ? " +
                "WHERE NOT EXISTS (SELECT 1 FROM favorite WHERE customer_id = ? AND car_id = ?)";
        jdbcTemplate.update(sql, customerId, carId, customerId, carId);
    }

    @Override
    public void remove(int customerId, int carId) {
        String sql = "DELETE FROM favorite WHERE customer_id = ? AND car_id = ?";
        jdbcTemplate.update(sql, customerId, carId);
    }
}
