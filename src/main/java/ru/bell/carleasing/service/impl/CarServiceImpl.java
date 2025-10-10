package ru.bell.carleasing.service.impl;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.carleasing.exception.VinAlreadyExistsException;
import ru.bell.carleasing.model.dto.CarDto;
import ru.bell.carleasing.model.dto.request.CarRequestDto;
import ru.bell.carleasing.model.dto.request.CarSearchRequestDto;
import ru.bell.carleasing.model.entity.CarEntity;
import ru.bell.carleasing.model.enumeration.CarStatus;
import ru.bell.carleasing.repository.CarRepository;
import ru.bell.carleasing.service.CarService;
import ru.bell.carleasing.service.MappingService;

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
    public void createCar(CarRequestDto carRequestDto) {
        log.info("Creating new car with VIN: {}.", carRequestDto.vin());

        if (carRepository.existsByVin(carRequestDto.vin())) {
            log.warn("Attempt to create car with existing VIN: {}.", carRequestDto.vin());
            throw new VinAlreadyExistsException("VIN '" + carRequestDto.vin() + "' already exists.");
        }

        CarEntity carEntity = new CarEntity(
            carRequestDto.vin(),
            carRequestDto.brand(),
            carRequestDto.model(),
            carRequestDto.releaseYear(),
            carRequestDto.price(),
            CarStatus.AVAILABLE
        );

        saveCar(carEntity);
        log.info("Car created successfully with VIN: {}.", carRequestDto.vin());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarDto> getAllCars() {
        log.info("Fetching all cars.");
        List<CarDto> result = mappingService.mapToCarDto(carRepository.findAll());

        log.info("Cars retrieved: {} .", result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarDto> searchCars(CarSearchRequestDto carSearchRequestDto) {
        log.info("Searching cars with criteria: brand={}, model={}, releaseYear={}.",
            carSearchRequestDto.brand(), carSearchRequestDto.model(), carSearchRequestDto.releaseYear());

        if (carSearchRequestDto.brand() == null && carSearchRequestDto.model() == null && carSearchRequestDto.releaseYear() == null) {
            log.info("Empty search request, returning empty list.");
            return List.of();
        }

        List<CarDto> result = performCarSearch(carSearchRequestDto);

        log.info("Cars matching search criteria found: {}.", result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CarEntity> getCarByVin(String vin) {
        log.info("Fetching car by VIN: {}.", vin);
        return carRepository.findByVin(vin);
    }

    private List<CarDto> performCarSearch(CarSearchRequestDto carSearchRequestDto) {
        if (carSearchRequestDto.brand() != null && carSearchRequestDto.model() != null && carSearchRequestDto.releaseYear() != null) {
            return mappingService.mapToCarDto(carRepository.findByBrandAndModelAndReleaseYear(
                carSearchRequestDto.brand(), carSearchRequestDto.model(), carSearchRequestDto.releaseYear()));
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
        return mappingService.mapToCarDto(carRepository.findByBrandAndModel(carSearchRequestDto.brand(), carSearchRequestDto.model()));
    }
}
