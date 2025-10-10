package ru.bell.carleasing.repository;

import java.util.List;
import java.util.Optional;
import ru.bell.carleasing.model.entity.CarEntity;

public interface CarRepository {
    Optional<CarEntity> findByVin(String vin);
    List<CarEntity> findByBrand(String brand);
    List<CarEntity> findByModel(String model);
    List<CarEntity> findByReleaseYear(int releaseYear);
    List<CarEntity> findByBrandAndModel(String brand, String model);
    List<CarEntity> findByBrandAndReleaseYear(String brand, int releaseYear);
    List<CarEntity> findByModelAndReleaseYear(String model, int releaseYear);
    List<CarEntity> findByBrandAndModelAndReleaseYear(String brand, String model, int releaseYear);
    boolean existsByVin(String vin);
    List<CarEntity> findAll();
    <S extends CarEntity> S save(S entity);
}
