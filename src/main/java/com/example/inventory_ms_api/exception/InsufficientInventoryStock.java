package com.example.inventory_ms_api.exception;

public class InsufficientInventoryStock extends RuntimeException {
    public InsufficientInventoryStock(String message) {
        super(message);
    }
}
