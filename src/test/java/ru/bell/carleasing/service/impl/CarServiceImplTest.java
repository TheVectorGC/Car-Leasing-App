package ru.bell.carleasing.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.bell.carleasing.exception.VinAlreadyExistsException;
import ru.bell.carleasing.model.dto.CarDto;
import ru.bell.carleasing.model.dto.request.CarRequestDto;
import ru.bell.carleasing.model.dto.request.CarSearchRequestDto;
import ru.bell.carleasing.model.entity.CarEntity;
import ru.bell.carleasing.model.enumeration.CarStatus;
import ru.bell.carleasing.repository.CarRepository;
import ru.bell.carleasing.service.MappingService;

@ExtendWith(MockitoExtension.class)
class CarServiceImplTest {

    @Mock
    private CarRepository carRepository;

    @Mock
    private MappingService mappingService;

    @InjectMocks
    private CarServiceImpl carService;

    private final String TEST_VIN = "ABCDE123456789012";
    private final String TEST_BRAND = "Lada";
    private final String TEST_MODEL = "Vesta";
    private final int TEST_YEAR = 2020;
    private final BigDecimal TEST_PRICE = new BigDecimal("25000.00");

    private CarRequestDto createCarRequestDto() {
        return new CarRequestDto(TEST_VIN, TEST_BRAND, TEST_MODEL, TEST_YEAR, TEST_PRICE);
    }

    private CarEntity createCarEntity() {
        return CarEntity.builder()
            .vin(TEST_VIN)
            .brand(TEST_BRAND)
            .model(TEST_MODEL)
            .releaseYear(TEST_YEAR)
            .price(TEST_PRICE)
            .status(CarStatus.AVAILABLE)
            .build();
    }

    private CarDto createCarDto() {
        return new CarDto(TEST_VIN, TEST_BRAND, TEST_MODEL, TEST_YEAR, TEST_PRICE, CarStatus.AVAILABLE);
    }

    @Test
    void createCar_WithValidData_ShouldSaveCar() {
        CarRequestDto requestDto = createCarRequestDto();
        when(carRepository.existsByVin(TEST_VIN)).thenReturn(false);

        carService.createCar(requestDto);

        verify(carRepository).existsByVin(TEST_VIN);
        verify(carRepository).save(any(CarEntity.class));
    }

    @Test
    void createCar_WithExistingVin_ShouldThrowException() {
        CarRequestDto requestDto = createCarRequestDto();
        when(carRepository.existsByVin(TEST_VIN)).thenReturn(true);

        VinAlreadyExistsException exception = assertThrows(
            VinAlreadyExistsException.class,
            () -> carService.createCar(requestDto)
        );

        assertEquals("VIN '" + TEST_VIN + "' already exists.", exception.getMessage());
        verify(carRepository, never()).save(any(CarEntity.class));
    }

    @Test
    void getAllCars_ShouldReturnAllCars() {
        CarEntity carEntity = createCarEntity();
        CarDto carDto = createCarDto();

        when(carRepository.findAll()).thenReturn(List.of(carEntity));
        when(mappingService.mapToCarDto(List.of(carEntity))).thenReturn(List.of(carDto));

        List<CarDto> result = carService.getAllCars();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TEST_VIN, result.get(0).vin());
        verify(carRepository).findAll();
        verify(mappingService).mapToCarDto(List.of(carEntity));
    }

    @Test
    void getCarByVin_WithExistingVin_ShouldReturnCar() {
        CarEntity carEntity = createCarEntity();
        when(carRepository.findByVin(TEST_VIN)).thenReturn(Optional.of(carEntity));

        Optional<CarEntity> result = carService.getCarByVin(TEST_VIN);

        assertTrue(result.isPresent());
        assertEquals(TEST_VIN, result.get().getVin());
        verify(carRepository).findByVin(TEST_VIN);
    }

    @Test
    void getCarByVin_WithNonExistingVin_ShouldReturnEmpty() {
        when(carRepository.findByVin(TEST_VIN)).thenReturn(Optional.empty());

        Optional<CarEntity> result = carService.getCarByVin(TEST_VIN);

        assertTrue(result.isEmpty());
        verify(carRepository).findByVin(TEST_VIN);
    }

    @Test
    void searchCars_WithAllCriteria_ShouldReturnFilteredResults() {
        CarSearchRequestDto searchDto = new CarSearchRequestDto(TEST_BRAND, TEST_MODEL, TEST_YEAR);
        CarEntity carEntity = createCarEntity();
        CarDto carDto = createCarDto();

        when(carRepository.findByBrandAndModelAndReleaseYear(TEST_BRAND, TEST_MODEL, TEST_YEAR))
            .thenReturn(List.of(carEntity));
        when(mappingService.mapToCarDto(List.of(carEntity))).thenReturn(List.of(carDto));

        List<CarDto> result = carService.searchCars(searchDto);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(carRepository).findByBrandAndModelAndReleaseYear(TEST_BRAND, TEST_MODEL, TEST_YEAR);
    }

    @Test
    void searchCars_WithBrandOnly_ShouldReturnBrandFilteredResults() {
        CarSearchRequestDto searchDto = new CarSearchRequestDto(TEST_BRAND, null, null);
        CarEntity carEntity = createCarEntity();
        CarDto carDto = createCarDto();

        when(carRepository.findByBrand(TEST_BRAND)).thenReturn(List.of(carEntity));
        when(mappingService.mapToCarDto(List.of(carEntity))).thenReturn(List.of(carDto));

        List<CarDto> result = carService.searchCars(searchDto);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(carRepository).findByBrand(TEST_BRAND);
    }

    @Test
    void searchCars_WithModelOnly_ShouldReturnModelFilteredResults() {
        CarSearchRequestDto searchDto = new CarSearchRequestDto(null, TEST_MODEL, null);
        CarEntity carEntity = createCarEntity();
        CarDto carDto = createCarDto();

        when(carRepository.findByModel(TEST_MODEL)).thenReturn(List.of(carEntity));
        when(mappingService.mapToCarDto(List.of(carEntity))).thenReturn(List.of(carDto));

        List<CarDto> result = carService.searchCars(searchDto);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(carRepository).findByModel(TEST_MODEL);
    }

    @Test
    void searchCars_WithReleaseYearOnly_ShouldReturnYearFilteredResults() {
        CarSearchRequestDto searchDto = new CarSearchRequestDto(null, null, TEST_YEAR);
        CarEntity carEntity = createCarEntity();
        CarDto carDto = createCarDto();

        when(carRepository.findByReleaseYear(TEST_YEAR)).thenReturn(List.of(carEntity));
        when(mappingService.mapToCarDto(List.of(carEntity))).thenReturn(List.of(carDto));

        List<CarDto> result = carService.searchCars(searchDto);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(carRepository).findByReleaseYear(TEST_YEAR);
    }

    @Test
    void searchCars_WithBrandAndYear_ShouldReturnCombinedFilteredResults() {
        CarSearchRequestDto searchDto = new CarSearchRequestDto(TEST_BRAND, null, TEST_YEAR);
        CarEntity carEntity = createCarEntity();
        CarDto carDto = createCarDto();

        when(carRepository.findByBrandAndReleaseYear(TEST_BRAND, TEST_YEAR)).thenReturn(List.of(carEntity));
        when(mappingService.mapToCarDto(List.of(carEntity))).thenReturn(List.of(carDto));

        List<CarDto> result = carService.searchCars(searchDto);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(carRepository).findByBrandAndReleaseYear(TEST_BRAND, TEST_YEAR);
    }

    @Test
    void searchCars_WithModelAndYear_ShouldReturnCombinedFilteredResults() {
          CarSearchRequestDto searchDto = new CarSearchRequestDto(null, TEST_MODEL, TEST_YEAR);
        CarEntity carEntity = createCarEntity();
        CarDto carDto = createCarDto();

        when(carRepository.findByModelAndReleaseYear(TEST_MODEL, TEST_YEAR)).thenReturn(List.of(carEntity));
        when(mappingService.mapToCarDto(List.of(carEntity))).thenReturn(List.of(carDto));

        List<CarDto> result = carService.searchCars(searchDto);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(carRepository).findByModelAndReleaseYear(TEST_MODEL, TEST_YEAR);
    }

    @Test
    void searchCars_WithBrandAndModel_ShouldReturnCombinedFilteredResults() {
        CarSearchRequestDto searchDto = new CarSearchRequestDto(TEST_BRAND, TEST_MODEL, null);
        CarEntity carEntity = createCarEntity();
        CarDto carDto = createCarDto();

        when(carRepository.findByBrandAndModel(TEST_BRAND, TEST_MODEL)).thenReturn(List.of(carEntity));
        when(mappingService.mapToCarDto(List.of(carEntity))).thenReturn(List.of(carDto));

        List<CarDto> result = carService.searchCars(searchDto);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(carRepository).findByBrandAndModel(TEST_BRAND, TEST_MODEL);
    }

    @Test
    void searchCars_WithEmptyCriteria_ShouldReturnEmptyList() {
        CarSearchRequestDto searchDto = new CarSearchRequestDto(null, null, null);

        List<CarDto> result = carService.searchCars(searchDto);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(carRepository, never()).findByBrand(anyString());
        verify(carRepository, never()).findByModel(anyString());
        verify(carRepository, never()).findByReleaseYear(anyInt());
    }

    @Test
    void saveCar_ShouldCallRepositorySave() {
        CarEntity carEntity = createCarEntity();

        carService.saveCar(carEntity);

        verify(carRepository).save(carEntity);
    }
}
