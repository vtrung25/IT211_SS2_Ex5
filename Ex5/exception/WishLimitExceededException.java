package com.example.b1_ss02_it211.exception;

public class WishLimitExceededException extends RuntimeException {
    public WishLimitExceededException(String message) {
        super(message);
    }
}
