package ru.bell.carleasing.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.bell.carleasing.model.entity.CarEntity;
import ru.bell.carleasing.model.enumeration.CarStatus;

@Repository
public interface CarRepository extends JpaRepository<CarEntity, String> {
    Optional<CarEntity> findByVin(String vin);
    List<CarEntity> findByBrand(String brand);
    List<CarEntity> findByModel(String model);
    List<CarEntity> findByReleaseYear(int releaseYear);
    List<CarEntity> findByBrandAndModel(String brand, String model);
    List<CarEntity> findByBrandAndReleaseYear(String brand, int releaseYear);
    List<CarEntity> findByModelAndReleaseYear(String model, int releaseYear);
    List<CarEntity> findByBrandAndModelAndReleaseYear(String brand, String model, int releaseYear);
    boolean existsByVin(String vin);
}
