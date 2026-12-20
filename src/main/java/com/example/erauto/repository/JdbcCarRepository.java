package com.example.erauto.repository;

import com.example.erauto.model.Car;
import com.example.erauto.model.CarFilter;
import com.example.erauto.model.CarPhoto;
import com.example.erauto.model.Feature;
import com.example.erauto.model.Showroom;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcCarRepository implements CarRepository {
    private final JdbcTemplate jdbcTemplate;

    // car + brand name + showroom name + first photo
    private static final String SELECT_CAR =
            "SELECT c.*, b.name AS brand_name, s.name AS showroom_name, COALESCE(u.name, u.login) AS seller_name, u.phone AS seller_phone, " +
            "(SELECT p.url FROM car_photo p WHERE p.car_id = c.id ORDER BY p.sort_order LIMIT 1) AS main_photo " +
            "FROM car c JOIN brand b ON c.brand_id = b.id LEFT JOIN showroom s ON c.showroom_id = s.id " +
            "LEFT JOIN customer u ON c.seller_id = u.id ";

    public JdbcCarRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // builds WHERE from the filter, values go to params (? protects from sql injection)
    private String where(CarFilter f, List<Object> params) {
        StringBuilder sql = new StringBuilder("WHERE c.status NOT IN ('На проверке', 'Отклонено')");
        if (f.getBrandId() != null) { sql.append(" AND c.brand_id = ?"); params.add(f.getBrandId()); }
        if (f.getShowroomId() != null) { sql.append(" AND c.showroom_id = ?"); params.add(f.getShowroomId()); }
        if (f.getPriceFrom() != null) { sql.append(" AND c.price >= ?"); params.add(f.getPriceFrom()); }
        if (f.getPriceTo() != null) { sql.append(" AND c.price <= ?"); params.add(f.getPriceTo()); }
        if (f.getYearFrom() != null) { sql.append(" AND c.release_year >= ?"); params.add(f.getYearFrom()); }
        if (f.getYearTo() != null) { sql.append(" AND c.release_year <= ?"); params.add(f.getYearTo()); }
        if (f.getEngineFrom() != null) { sql.append(" AND c.engine_volume >= ?"); params.add(f.getEngineFrom()); }
        if (f.getEngineTo() != null) { sql.append(" AND c.engine_volume <= ?"); params.add(f.getEngineTo()); }
        if (f.getFuel() != null && !f.getFuel().isBlank()) { sql.append(" AND c.fuel = ?"); params.add(f.getFuel()); }
        if (f.getBody() != null && !f.getBody().isBlank()) { sql.append(" AND c.body = ?"); params.add(f.getBody()); }
        if (f.getGearbox() != null && !f.getGearbox().isBlank()) { sql.append(" AND c.gearbox = ?"); params.add(f.getGearbox()); }
        if ("new".equals(f.getCondition())) sql.append(" AND c.mileage = 0");
        if ("used".equals(f.getCondition())) sql.append(" AND c.mileage > 0");
        if (f.getModel() != null && !f.getModel().isBlank()) {
            sql.append(" AND LOWER(CONCAT(b.name, ' ', c.model)) LIKE ?");
            params.add("%" + f.getModel().toLowerCase() + "%");
        }
        return sql.toString();
    }

    @Override
    public List<Car> search(CarFilter filter) {
        List<Object> params = new ArrayList<>();
        String order = switch (filter.getSort() == null ? "" : filter.getSort()) {
            case "price_desc" -> " ORDER BY c.price DESC";
            case "year_desc" -> " ORDER BY c.release_year DESC, c.price";
            case "mileage_asc" -> " ORDER BY c.mileage, c.price";
            default -> " ORDER BY c.price";
        };
        String sql = SELECT_CAR + where(filter, params) + order;
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Car.class), params.toArray());
    }

    // which showrooms have cars for this filter and how many
    @Override
    public List<Showroom> showroomsFor(CarFilter filter) {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT s.id, s.name, s.address, s.phone, s.hours, s.lat, s.lng, COUNT(c.id) AS car_count " +
                "FROM car c JOIN brand b ON c.brand_id = b.id JOIN showroom s ON c.showroom_id = s.id " +
                where(filter, params) + " AND c.status <> 'Продана' " +
                "GROUP BY s.id, s.name, s.address, s.phone, s.hours, s.lat, s.lng ORDER BY car_count DESC, s.name";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Showroom.class), params.toArray());
    }

    @Override
    public Optional<Car> findById(int id) {
        String sql = SELECT_CAR + "WHERE c.id = ?";
        List<Car> list = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Car.class), id);
        return list.stream().findFirst();
    }

    // same body type, price close (+- 40%), not this car
    @Override
    public List<Car> findSimilar(Car car) {
        String sql = SELECT_CAR + "WHERE c.id <> ? AND c.status NOT IN ('На проверке', 'Отклонено') AND c.body = ? AND c.price BETWEEN ? AND ? ORDER BY ABS(c.price - ?) LIMIT 3";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Car.class),
                car.getId(), car.getBody(), car.getPrice() * 6 / 10, car.getPrice() * 14 / 10, car.getPrice());
    }

    @Override
    public int save(Car c) {
        String sql = "INSERT INTO car (brand_id, showroom_id, model, release_year, price, mileage, fuel, engine_volume, " +
                "gearbox, drive, body, color, status, description, seller_id, phone) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"});
            ps.setInt(1, c.getBrandId());
            ps.setObject(2, c.getShowroomId());
            ps.setString(3, c.getModel());
            ps.setInt(4, c.getReleaseYear());
            ps.setInt(5, c.getPrice());
            ps.setInt(6, c.getMileage());
            ps.setString(7, c.getFuel());
            ps.setDouble(8, c.getEngineVolume());
            ps.setString(9, c.getGearbox());
            ps.setString(10, c.getDrive());
            ps.setString(11, c.getBody());
            ps.setString(12, c.getColor());
            ps.setString(13, c.getStatus());
            ps.setString(14, c.getDescription());
            ps.setObject(15, c.getSellerId());
            ps.setString(16, c.getPhone());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().intValue();
    }

    @Override
    public void update(int id, Car c) {
        String sql = "UPDATE car SET brand_id = ?, showroom_id = ?, model = ?, release_year = ?, price = ?, mileage = ?, fuel = ?, " +
                "engine_volume = ?, gearbox = ?, drive = ?, body = ?, color = ?, status = ?, description = ?, phone = ? WHERE id = ?";
        jdbcTemplate.update(sql, c.getBrandId(), c.getShowroomId(), c.getModel(), c.getReleaseYear(), c.getPrice(), c.getMileage(),
                c.getFuel(), c.getEngineVolume(), c.getGearbox(), c.getDrive(), c.getBody(), c.getColor(), c.getStatus(), c.getDescription(), c.getPhone(), id);
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM car WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    @Override
    public List<CarPhoto> findPhotos(int carId) {
        String sql = "SELECT * FROM car_photo WHERE car_id = ? ORDER BY sort_order";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(CarPhoto.class), carId);
    }

    @Override
    public void savePhotos(int carId, List<CarPhoto> photos) {
        jdbcTemplate.update("DELETE FROM car_photo WHERE car_id = ?", carId);
        for (int i = 0; i < photos.size(); i++) {
            CarPhoto p = photos.get(i);
            jdbcTemplate.update("INSERT INTO car_photo (car_id, url, caption, sort_order) VALUES (?, ?, ?, ?)",
                    carId, p.getUrl(), p.getCaption(), i);
        }
    }

    @Override
    public List<Feature> findAllFeatures() {
        String sql = "SELECT * FROM feature ORDER BY id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Feature.class));
    }

    // options of one car through the N:M table
    @Override
    public List<Feature> findFeatures(int carId) {
        String sql = "SELECT f.* FROM feature f JOIN car_feature cf ON cf.feature_id = f.id WHERE cf.car_id = ? ORDER BY f.id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Feature.class), carId);
    }

    @Override
    public void saveFeatures(int carId, List<Integer> featureIds) {
        jdbcTemplate.update("DELETE FROM car_feature WHERE car_id = ?", carId);
        for (int featureId : featureIds) {
            jdbcTemplate.update("INSERT INTO car_feature (car_id, feature_id) VALUES (?, ?)", carId, featureId);
        }
    }

    // used when a cash purchase is confirmed or paid
    @Override
    public void updateStatus(int id, String status) {
        String sql = "UPDATE car SET status = ? WHERE id = ?";
        jdbcTemplate.update(sql, status, id);
    }

    // listings of one seller, all statuses (for "my listings")
    @Override
    public List<Car> findBySeller(int sellerId) {
        String sql = SELECT_CAR + "WHERE c.seller_id = ? ORDER BY c.id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Car.class), sellerId);
    }

    // all private listings for the admin, new ones first
    @Override
    public List<Car> findListings() {
        String sql = SELECT_CAR + "WHERE c.seller_id IS NOT NULL ORDER BY CASE WHEN c.status = 'На проверке' THEN 0 ELSE 1 END, c.id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Car.class));
    }
}
