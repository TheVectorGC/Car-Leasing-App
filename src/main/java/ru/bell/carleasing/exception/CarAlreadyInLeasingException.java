package ru.bell.carleasing.exception;

public class CarAlreadyInLeasingException extends RuntimeException {
    public CarAlreadyInLeasingException(String message) {
        super(message);
    }
}
