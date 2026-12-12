package com.test.serverapp.error;

public class DataLockException extends RuntimeException {

    public DataLockException(String message) {
        super(message);
    }
}
