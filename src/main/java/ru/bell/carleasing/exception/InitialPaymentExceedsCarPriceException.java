package ru.bell.carleasing.exception;

public class InitialPaymentExceedsCarPriceException extends RuntimeException {
    public InitialPaymentExceedsCarPriceException(String message) {
        super(message);
    }
}
