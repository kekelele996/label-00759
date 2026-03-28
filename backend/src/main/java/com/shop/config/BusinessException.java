package com.shop.config;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
