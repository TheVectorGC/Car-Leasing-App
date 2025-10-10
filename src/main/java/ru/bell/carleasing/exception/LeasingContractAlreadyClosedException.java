package ru.bell.carleasing.exception;

public class LeasingContractAlreadyClosedException extends RuntimeException {
    public LeasingContractAlreadyClosedException(String message) {
        super(message);
    }
}
