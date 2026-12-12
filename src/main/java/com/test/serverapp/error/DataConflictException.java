package com.test.serverapp.error;

/** The request conflicts with the current state of the resource (409). */
public class DataConflictException extends RuntimeException {

    public DataConflictException(String message) {
        super(message);
    }
}
