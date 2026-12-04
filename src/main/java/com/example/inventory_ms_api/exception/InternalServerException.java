package com.example.inventory_ms_api.exception;

public class InternalServerException extends RuntimeException {
    private String internalMessage;
    public InternalServerException(String message , String internalMessage) {
        super(message);
        this.internalMessage = internalMessage;
    }
    public String getInternalMessage(){
        return this.internalMessage;
    }
}
