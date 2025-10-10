package ru.bell.carleasing.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.bell.carleasing.model.dto.CarDto;
import ru.bell.carleasing.model.dto.request.CarRequestDto;
import ru.bell.carleasing.model.dto.request.CarSearchRequestDto;
import ru.bell.carleasing.service.CarService;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/cars")
public class CarController {
    private final CarService carService;

    @PostMapping
    public ResponseEntity<Void> createCar(@Valid @RequestBody CarRequestDto carRequestDto) {
        carService.createCar(carRequestDto);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<CarDto>> getAllCars() {
        return ResponseEntity.ok(carService.getAllCars());
    }

    @GetMapping("/search")
    public ResponseEntity<List<CarDto>> searchCars(@Valid @ModelAttribute CarSearchRequestDto carSearchRequestDto) {
        return ResponseEntity.ok(carService.searchCars(carSearchRequestDto));
    }
}
