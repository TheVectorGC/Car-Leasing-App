package ru.bell.carleasing.service.impl;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.carleasing.exception.VinAlreadyExistsException;
import ru.bell.carleasing.model.dto.CarDto;
import ru.bell.carleasing.model.dto.request.CarSearchRequestDto;
import ru.bell.carleasing.model.entity.CarEntity;
import ru.bell.carleasing.model.enumeration.CarStatus;
import ru.bell.carleasing.repository.CarRepository;
import ru.bell.carleasing.service.CarService;

@Slf4j
@Service
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {
    private final CarRepository carRepository;
    private final MappingService mappingService;

    @Override
    @Transactional
    public void saveCar(CarEntity carEntity) {
        carRepository.save(carEntity);
    }

    @Override
    @Transactional
    public void createCar(CarDto carDto) {
        if (carRepository.existsByVin(carDto.vin())) {
            throw new VinAlreadyExistsException("VIN '" + carDto.vin() + "' already exists.");
        }

        CarEntity carEntity = new CarEntity(
            carDto.vin(),
            carDto.brand(),
            carDto.model(),
            carDto.releaseYear(),
            carDto.price(),
            CarStatus.AVAILABLE
        );

        saveCar(carEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarDto> getAllCars() {
        return mappingService.mapToCarDto(carRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarDto> searchCars(CarSearchRequestDto carSearchRequestDto) {
        if (carSearchRequestDto.brand() == null && carSearchRequestDto.model() == null && carSearchRequestDto.releaseYear() == null) {
            return List.of();
        }

        if (carSearchRequestDto.model() == null && carSearchRequestDto.releaseYear() == null) {
            return mappingService.mapToCarDto(carRepository.findByBrand(carSearchRequestDto.brand()));
        }
        if (carSearchRequestDto.brand() == null && carSearchRequestDto.releaseYear() == null) {
            return mappingService.mapToCarDto(carRepository.findByModel(carSearchRequestDto.model()));
        }
        if (carSearchRequestDto.brand() == null && carSearchRequestDto.model() == null) {
            return mappingService.mapToCarDto(carRepository.findByReleaseYear(carSearchRequestDto.releaseYear()));
        }

        if (carSearchRequestDto.brand() == null) {
            return mappingService.mapToCarDto(carRepository.findByModelAndReleaseYear(carSearchRequestDto.model(), carSearchRequestDto.releaseYear()));
        }
        if (carSearchRequestDto.model() == null) {
            return mappingService.mapToCarDto(carRepository.findByBrandAndReleaseYear(carSearchRequestDto.brand(), carSearchRequestDto.releaseYear()));
        }
        if (carSearchRequestDto.releaseYear() == null) {
            return mappingService.mapToCarDto(carRepository.findByBrandAndModel(carSearchRequestDto.brand(), carSearchRequestDto.model()));
        }

        return mappingService.mapToCarDto(carRepository.findByBrandAndModelAndReleaseYear(carSearchRequestDto.brand(),
            carSearchRequestDto.model(), carSearchRequestDto.releaseYear()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CarEntity> getCarByVin(String vin) {
        return carRepository.findByVin(vin);
    }
}
