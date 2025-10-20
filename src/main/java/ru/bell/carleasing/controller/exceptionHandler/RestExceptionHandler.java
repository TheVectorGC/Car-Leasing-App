package ru.bell.carleasing.controller.exceptionHandler;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.bell.carleasing.exception.CarAlreadyInLeasingException;
import ru.bell.carleasing.exception.CarNotFoundException;
import ru.bell.carleasing.exception.ClientNotFoundException;
import ru.bell.carleasing.exception.InitialPaymentExceedsCarPriceException;
import ru.bell.carleasing.exception.LeasingContractAlreadyClosedException;
import ru.bell.carleasing.exception.LeasingContractNotFoundException;
import ru.bell.carleasing.exception.PassportNumberAlreadyExistsException;
import ru.bell.carleasing.exception.PaymentAmountMismatchException;
import ru.bell.carleasing.exception.PhoneNumberAlreadyExistsException;
import ru.bell.carleasing.exception.VinAlreadyExistsException;

@Slf4j
@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleMethodArgumentNotValidException(
        MethodArgumentNotValidException ex
    ) {
        Map<String, List<String>> validationErrors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error -> {
            String fieldName = error.getField();
            String errorMessage = error.getDefaultMessage();

            validationErrors.computeIfAbsent(fieldName, k -> new ArrayList<>()).add(errorMessage);
        });
        log.warn("MethodArgumentNotValidException: {}", ex.getMessage());
        return buildValidationErrorResponse(
            validationErrors
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<StandardErrorResponse> handleAccessDeniedException(AccessDeniedException ex) {
        log.warn("AccessDeniedException: {}", ex.getMessage());
        return buildStandardErrorResponse("Access Denied", "You don't have permission to access this resource", HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<StandardErrorResponse> handleBadCredentialsException(BadCredentialsException ex) {
        log.warn("BadCredentialsException: {}", ex.getMessage());
        return buildStandardErrorResponse("Authentication Failed", "Invalid username or password", HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(CarAlreadyInLeasingException.class)
    public ResponseEntity<StandardErrorResponse> handleCarAlreadyInLeasingException(CarAlreadyInLeasingException ex) {
        log.warn("CarAlreadyInLeasingException: {}", ex.getMessage());
        return buildStandardErrorResponse("CarAlreadyInLeasingException", ex.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(CarNotFoundException.class)
    public ResponseEntity<StandardErrorResponse> handleCarNotFoundException(CarNotFoundException ex) {
        log.warn("CarNotFoundException: {}", ex.getMessage());
        return buildStandardErrorResponse("CarNotFoundException", ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ClientNotFoundException.class)
    public ResponseEntity<StandardErrorResponse> handleClientNotFoundException(ClientNotFoundException ex) {
        log.warn("ClientNotFoundException: {}", ex.getMessage());
        return buildStandardErrorResponse("ClientNotFoundException", ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InitialPaymentExceedsCarPriceException.class)
    public ResponseEntity<StandardErrorResponse> handleInitialPaymentExceedsCarPriceException(InitialPaymentExceedsCarPriceException ex) {
        log.warn("InitialPaymentExceedsCarPriceException: {}", ex.getMessage());
        return buildStandardErrorResponse("InitialPaymentExceedsCarPriceException", ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(LeasingContractAlreadyClosedException.class)
    public ResponseEntity<StandardErrorResponse> handleLeasingContractAlreadyClosedException(LeasingContractAlreadyClosedException ex) {
        log.warn("LeasingContractAlreadyClosedException: {}", ex.getMessage());
        return buildStandardErrorResponse("LeasingContractAlreadyClosedException", ex.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(LeasingContractNotFoundException.class)
    public ResponseEntity<StandardErrorResponse> handleLeasingContractNotFoundException(LeasingContractNotFoundException ex) {
        log.warn("LeasingContractNotFoundException: {}", ex.getMessage());
        return buildStandardErrorResponse("LeasingContractNotFoundException", ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(PassportNumberAlreadyExistsException.class)
    public ResponseEntity<StandardErrorResponse> handlePassportNumberAlreadyExistsException(PassportNumberAlreadyExistsException ex) {
        log.warn("PassportNumberAlreadyExistsException: {}", ex.getMessage());
        return buildStandardErrorResponse("PassportNumberAlreadyExistsException", ex.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(PaymentAmountMismatchException.class)
    public ResponseEntity<StandardErrorResponse> handlePaymentAmountMismatchException(PaymentAmountMismatchException ex) {
        log.warn("PaymentAmountMismatchException: {}", ex.getMessage());
        return buildStandardErrorResponse("PaymentAmountMismatchException", ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(PhoneNumberAlreadyExistsException.class)
    public ResponseEntity<StandardErrorResponse> handlePhoneNumberAlreadyExistsException(PhoneNumberAlreadyExistsException ex) {
        log.warn("PhoneNumberAlreadyExistsException: {}", ex.getMessage());
        return buildStandardErrorResponse("PhoneNumberAlreadyExistsException", ex.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(VinAlreadyExistsException.class)
    public ResponseEntity<StandardErrorResponse> handleVinAlreadyExistsException(VinAlreadyExistsException ex) {
        log.warn("VinAlreadyExistsException: {}", ex.getMessage());
        return buildStandardErrorResponse("VinAlreadyExistsException", ex.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<StandardErrorResponse> handleRuntimeException(RuntimeException ex) {
        log.error("Unexpected error occurred: {}", ex.getMessage(), ex);
        return buildStandardErrorResponse(
            "Internal Server Error",
            "An unexpected error occurred. Please try again later.",
            HttpStatus.INTERNAL_SERVER_ERROR
        );
    }

    private ResponseEntity<StandardErrorResponse> buildStandardErrorResponse(String error, String message, HttpStatus status) {
        StandardErrorResponse standardErrorResponse = new StandardErrorResponse(
            error,
            message,
            LocalDateTime.now(),
            status.value()
        );
        return new ResponseEntity<>(standardErrorResponse, status);
    }

    private ResponseEntity<ValidationErrorResponse> buildValidationErrorResponse(Map<String, List<String>> validationErrors) {
        ValidationErrorResponse validationErrorResponse = new ValidationErrorResponse(
            "Validation Error",
            validationErrors,
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value()
        );
        return new ResponseEntity<>(validationErrorResponse, HttpStatus.BAD_REQUEST);
    }
}
