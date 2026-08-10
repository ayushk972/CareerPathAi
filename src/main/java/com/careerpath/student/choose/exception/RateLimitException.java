package com.careerpath.student.choose.exception;

@SuppressWarnings("serial")
public class RateLimitException extends RuntimeException {
    public RateLimitException(String message) {
        super(message);
    }
}
