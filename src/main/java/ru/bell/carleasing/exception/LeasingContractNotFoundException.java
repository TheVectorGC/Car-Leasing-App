package ru.bell.carleasing.exception;

public class LeasingContractNotFoundException extends RuntimeException {
    public LeasingContractNotFoundException(String message) {
        super(message);
    }
}
