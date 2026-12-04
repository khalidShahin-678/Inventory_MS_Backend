package com.example.inventory_ms_api.dto;

import com.example.inventory_ms_api.model.Category;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.lang.NonNull;

public record CreateItemRequest(
        @NotNull(message = "arName can't be null")
        String arName ,
        @NotNull(message = "enName can't be null")
        String enName,
        String barcode,
        @PositiveOrZero(message = "Quantity must be positive or zero")
        Long quantity,
        @NotNull( message = "category is required")
        Category category) {
}
