package ru.bell.carleasing.exception;

public class PassportNumberAlreadyExistsException extends RuntimeException {
    public PassportNumberAlreadyExistsException(String message) {
        super(message);
    }
}
