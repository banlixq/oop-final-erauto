package com.example.erauto.repository;

import com.example.erauto.model.Brand;
import com.example.erauto.model.Showroom;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcShowroomRepository implements ShowroomRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcShowroomRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // every showroom with the number of cars (LEFT JOIN + COUNT + GROUP BY)
    @Override
    public List<Showroom> findAll() {
        String sql = "SELECT s.*, COUNT(c.id) AS car_count FROM showroom s " +
                "LEFT JOIN car c ON c.showroom_id = s.id AND c.status <> 'Продана' " +
                "GROUP BY s.id, s.name, s.address, s.phone, s.hours, s.lat, s.lng, s.description ORDER BY s.id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Showroom.class));
    }

    @Override
    public Optional<Showroom> findById(int id) {
        String sql = "SELECT * FROM showroom WHERE id = ?";
        List<Showroom> list = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Showroom.class), id);
        return list.stream().findFirst();
    }

    @Override
    public int save(Showroom s) {
        String sql = "INSERT INTO showroom (name, address, phone, hours, lat, lng, description) VALUES (?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, s.getName());
            ps.setString(2, s.getAddress());
            ps.setString(3, s.getPhone());
            ps.setString(4, s.getHours());
            ps.setDouble(5, s.getLat());
            ps.setDouble(6, s.getLng());
            ps.setString(7, s.getDescription());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().intValue();
    }

    @Override
    public void update(int id, Showroom s) {
        String sql = "UPDATE showroom SET name = ?, address = ?, phone = ?, hours = ?, lat = ?, lng = ?, description = ? WHERE id = ?";
        jdbcTemplate.update(sql, s.getName(), s.getAddress(), s.getPhone(), s.getHours(), s.getLat(), s.getLng(), s.getDescription(), id);
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM showroom WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    @Override
    public int countCars(int showroomId) {
        String sql = "SELECT COUNT(*) FROM car WHERE showroom_id = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, showroomId);
    }

    // brands of one showroom through the N:M table
    @Override
    public List<Brand> findBrands(int showroomId) {
        String sql = "SELECT b.* FROM brand b JOIN showroom_brand sb ON sb.brand_id = b.id WHERE sb.showroom_id = ? ORDER BY b.name";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Brand.class), showroomId);
    }

    // delete old links and insert new ones
    @Override
    public void saveBrands(int showroomId, List<Integer> brandIds) {
        jdbcTemplate.update("DELETE FROM showroom_brand WHERE showroom_id = ?", showroomId);
        for (int brandId : brandIds) {
            jdbcTemplate.update("INSERT INTO showroom_brand (showroom_id, brand_id) VALUES (?, ?)", showroomId, brandId);
        }
    }

    @Override
    public boolean sellsBrand(int showroomId, int brandId) {
        String sql = "SELECT COUNT(*) FROM showroom_brand WHERE showroom_id = ? AND brand_id = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, showroomId, brandId) > 0;
    }
}
