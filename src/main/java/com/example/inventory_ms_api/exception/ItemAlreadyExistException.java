package com.example.inventory_ms_api.exception;

public class ItemAlreadyExistException extends RuntimeException {
    private String codeError;
    public ItemAlreadyExistException(String message , String codeError) {
        super(message);
        this.codeError = codeError;
    }
}
