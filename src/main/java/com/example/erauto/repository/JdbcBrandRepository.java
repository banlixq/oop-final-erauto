package com.example.erauto.repository;

import com.example.erauto.model.Brand;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcBrandRepository implements BrandRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcBrandRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Brand> findAll() {
        String sql = "SELECT * FROM brand ORDER BY name";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Brand.class));
    }

    @Override
    public Optional<Brand> findById(int id) {
        String sql = "SELECT * FROM brand WHERE id = ?";
        List<Brand> list = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Brand.class), id);
        return list.stream().findFirst();
    }

    // insert and return the new id
    @Override
    public int save(Brand brand) {
        String sql = "INSERT INTO brand (name, country) VALUES (?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, brand.getName());
            ps.setString(2, brand.getCountry());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().intValue();
    }

    @Override
    public void update(int id, Brand brand) {
        String sql = "UPDATE brand SET name = ?, country = ? WHERE id = ?";
        jdbcTemplate.update(sql, brand.getName(), brand.getCountry(), id);
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM brand WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    @Override
    public int countCars(int brandId) {
        String sql = "SELECT COUNT(*) FROM car WHERE brand_id = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, brandId);
    }
}
