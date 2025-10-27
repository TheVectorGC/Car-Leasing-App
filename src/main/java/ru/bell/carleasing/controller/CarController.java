package ru.bell.carleasing.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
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
import ru.bell.carleasing.controller.exceptionHandler.StandardErrorResponse;
import ru.bell.carleasing.controller.exceptionHandler.ValidationErrorResponse;
import ru.bell.carleasing.model.dto.CarDto;
import ru.bell.carleasing.model.dto.rabbitmq.CarCreationMessage;
import ru.bell.carleasing.model.dto.rabbitmq.RabbitMQMessage;
import ru.bell.carleasing.model.dto.request.CarRequestDto;
import ru.bell.carleasing.model.dto.request.CarSearchRequestDto;
import ru.bell.carleasing.service.CarService;
import ru.bell.carleasing.service.RabbitMQService;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/cars")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Car Management", description = "APIs for managing cars in the leasing system.")
public class CarController {
    private final CarService carService;
    private final RabbitMQService rabbitMQService;

    @Operation(
        summary = "Create a new car",
        description = "Registers a new car in the system. Validates VIN uniqueness and car details."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "202", description = "Car creation request accepted for processing."),
        @ApiResponse(responseCode = "400", description = "Validation error in request data.",
            content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Car with specified VIN already exists.",
            content = @Content(schema = @Schema(implementation = StandardErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<Void> createCar(@Valid @RequestBody CarRequestDto carRequestDto) {
        log.info("Sending car creation request to RabbitMQ for VIN: {}", carRequestDto.vin());

        CarCreationMessage carCreationMessage = new CarCreationMessage(
            new RabbitMQMessage(UUID.randomUUID(), "CAR_CREATION", System.currentTimeMillis()),
            carRequestDto
        );

        rabbitMQService.sendCarCreationMessage(carCreationMessage);

        log.info("Car creation request sent to RabbitMQ for VIN: {}", carRequestDto.vin());
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }

    @Operation(
        summary = "Get all cars",
        description = "Retrieves a list of all cars available in the system."
    )
    @ApiResponse(responseCode = "200", description = "List of cars retrieved successfully.")
    @GetMapping
    public ResponseEntity<List<CarDto>> getAllCars() {
        return ResponseEntity.ok(carService.getAllCars());
    }

    @Operation(
        summary = "Search cars",
        description = "Searches cars by brand, model, release year. All parameters are optional."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Search completed successfully."),
        @ApiResponse(responseCode = "400", description = "Invalid search parameters.",
            content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class)))
    })
    @GetMapping("/search")
    public ResponseEntity<List<CarDto>> searchCars(@Valid @ModelAttribute CarSearchRequestDto carSearchRequestDto) {
        return ResponseEntity.ok(carService.searchCars(carSearchRequestDto));
    }
}
