package ru.bell.carleasing.service;

import java.util.List;
import java.util.Optional;
import ru.bell.carleasing.model.dto.CarDto;
import ru.bell.carleasing.model.dto.request.CarRequestDto;
import ru.bell.carleasing.model.dto.request.CarSearchRequestDto;
import ru.bell.carleasing.model.entity.CarEntity;

public interface CarService {
    void saveCar(CarEntity carEntity);
    void createCar(CarRequestDto carRequestDto);
    List<CarDto> getAllCars();
    List<CarDto> searchCars(CarSearchRequestDto carSearchRequestDto);
    Optional<CarEntity> getCarByVin(String vin);
}
