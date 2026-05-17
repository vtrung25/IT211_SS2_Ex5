package com.example.b1_ss02_it211.exception;

public class FutureEventNotFoundException extends RuntimeException {
    public FutureEventNotFoundException(Long id) {
        super("Không tìm thấy sự kiện tương lai với ID: " + id);
    }
}
