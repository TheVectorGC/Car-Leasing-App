package ru.bell.carleasing.exception;

public class VinAlreadyExistsException extends RuntimeException {
    public VinAlreadyExistsException(String message) {
        super(message);
    }
}
