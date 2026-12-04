package com.example.inventory_ms_api.dto;

import com.example.inventory_ms_api.model.Category;
import com.example.inventory_ms_api.model.Item;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.aspectj.weaver.ast.Not;

public record ItemResponse(
        @NotNull
        Long id ,
        @NotNull
        String arName,
        @NotNull
        String enName,
        String barcode,
        @NotNull
        @PositiveOrZero
        Long quantity,
        @NotNull
        Category category
) {
    public ItemResponse (Item item){
        this(
                item.getId(),
                item.getArName(),
                item.getEnName(),
                item.getBarcode(),
                item.getQuantity(),
                item.getCategory()
        );
    }
}
