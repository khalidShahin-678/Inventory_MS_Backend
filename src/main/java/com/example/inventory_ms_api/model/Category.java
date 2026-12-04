package com.example.inventory_ms_api.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Category {
    GENERAL,
    TAB,
    SYRUP,
    VIAL,
    SUPP,
    CREAM,
    DROP;

    @JsonCreator
    public static Category fromString(String value){
        if(value==null) return null;

        try{
            return Category.valueOf(value.toUpperCase().trim());
        }
            catch (IllegalArgumentException exc){
            throw new IllegalArgumentException("'" + value.trim()+ "' is not a valid category type");
        }
    }
}
