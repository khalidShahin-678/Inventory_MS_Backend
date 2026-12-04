package com.example.inventory_ms_api.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Type {
    ADD,
    WITHDRAW,
    ADJUST;


    @JsonCreator
    public static Type fromString(String value){
        if(value==null) return null;

        try{
            return Type.valueOf(value.toUpperCase().trim());
        }
        catch (IllegalArgumentException exc){
            throw new IllegalArgumentException("'" + value.trim()+ "' is not a valid Type");
        }
    }
}
