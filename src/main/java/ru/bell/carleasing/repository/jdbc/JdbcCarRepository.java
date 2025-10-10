package ru.bell.carleasing.repository.jdbc;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ru.bell.carleasing.model.entity.CarEntity;
import ru.bell.carleasing.model.enumeration.CarStatus;
import ru.bell.carleasing.repository.CarRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
@RequiredArgsConstructor
public class JdbcCarRepository implements CarRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String FIND_BY_VIN = "SELECT vin, brand, model, release_year, price, status FROM cars WHERE vin = ?";
    private static final String FIND_BY_BRAND = "SELECT vin, brand, model, release_year, price, status FROM cars WHERE brand = ?";
    private static final String FIND_BY_MODEL = "SELECT vin, brand, model, release_year, price, status FROM cars WHERE model = ?";
    private static final String FIND_BY_RELEASE_YEAR = "SELECT vin, brand, model, release_year, price, status FROM cars WHERE release_year = ?";
    private static final String FIND_BY_BRAND_AND_MODEL = "SELECT vin, brand, model, release_year, price, status FROM cars WHERE brand = ? AND model = ?";
    private static final String FIND_BY_BRAND_AND_RELEASE_YEAR = "SELECT vin, brand, model, release_year, price, status FROM cars WHERE brand = ? AND release_year = ?";
    private static final String FIND_BY_MODEL_AND_RELEASE_YEAR = "SELECT vin, brand, model, release_year, price, status FROM cars WHERE model = ? AND release_year = ?";
    private static final String FIND_BY_BRAND_AND_MODEL_AND_RELEASE_YEAR = "SELECT vin, brand, model, release_year, price, status FROM cars WHERE brand = ? AND model = ? AND release_year = ?";
    private static final String EXISTS_BY_VIN = "SELECT COUNT(*) FROM cars WHERE vin = ?";
    private static final String FIND_ALL = "SELECT vin, brand, model, release_year, price, status FROM cars";
    private static final String INSERT_CAR = "INSERT INTO cars (vin, brand, model, release_year, price, status) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_CAR = "UPDATE cars SET brand = ?, model = ?, release_year = ?, price = ?, status = ? WHERE vin = ?";

    private final CarRowMapper rowMapper = new CarRowMapper();

    @Override
    public Optional<CarEntity> findByVin(String vin) {
        try {
            CarEntity car = jdbcTemplate.queryForObject(FIND_BY_VIN, rowMapper, vin);
            return Optional.of(car);
        }
        catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<CarEntity> findByBrand(String brand) {
        return jdbcTemplate.query(FIND_BY_BRAND, rowMapper, brand);
    }

    @Override
    public List<CarEntity> findByModel(String model) {
        return jdbcTemplate.query(FIND_BY_MODEL, rowMapper, model);
    }

    @Override
    public List<CarEntity> findByReleaseYear(int releaseYear) {
        return jdbcTemplate.query(FIND_BY_RELEASE_YEAR, rowMapper, releaseYear);
    }

    @Override
    public List<CarEntity> findByBrandAndModel(String brand, String model) {
        return jdbcTemplate.query(FIND_BY_BRAND_AND_MODEL, rowMapper, brand, model);
    }

    @Override
    public List<CarEntity> findByBrandAndReleaseYear(String brand, int releaseYear) {
        return jdbcTemplate.query(FIND_BY_BRAND_AND_RELEASE_YEAR, rowMapper, brand, releaseYear);
    }

    @Override
    public List<CarEntity> findByModelAndReleaseYear(String model, int releaseYear) {
        return jdbcTemplate.query(FIND_BY_MODEL_AND_RELEASE_YEAR, rowMapper, model, releaseYear);
    }

    @Override
    public List<CarEntity> findByBrandAndModelAndReleaseYear(String brand, String model, int releaseYear) {
        return jdbcTemplate.query(FIND_BY_BRAND_AND_MODEL_AND_RELEASE_YEAR, rowMapper, brand, model, releaseYear);
    }

    @Override
    public boolean existsByVin(String vin) {
        Integer count = jdbcTemplate.queryForObject(EXISTS_BY_VIN, Integer.class, vin);
        return count != null && count > 0;
    }

    @Override
    public List<CarEntity> findAll() {
        return jdbcTemplate.query(FIND_ALL, rowMapper);
    }

    @Override
    public <S extends CarEntity> S save(S entity) {
        if (existsByVin(entity.getVin())) {
            jdbcTemplate.update(UPDATE_CAR,
                entity.getBrand(),
                entity.getModel(),
                entity.getReleaseYear(),
                entity.getPrice(),
                entity.getStatus().name(),
                entity.getVin()
            );
        }
        else {
            jdbcTemplate.update(INSERT_CAR,
                entity.getVin(),
                entity.getBrand(),
                entity.getModel(),
                entity.getReleaseYear(),
                entity.getPrice(),
                entity.getStatus().name()
            );
        }
        return entity;
    }

    private static class CarRowMapper implements RowMapper<CarEntity> {
        @Override
        public CarEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
            return CarEntity.builder()
                .vin(rs.getString("vin"))
                .brand(rs.getString("brand"))
                .model(rs.getString("model"))
                .releaseYear(rs.getInt("release_year"))
                .price(rs.getBigDecimal("price"))
                .status(CarStatus.valueOf(rs.getString("status")))
                .build();
        }
    }
}