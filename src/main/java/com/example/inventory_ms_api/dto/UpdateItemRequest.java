package com.example.inventory_ms_api.dto;

import com.example.inventory_ms_api.model.Category;
import com.example.inventory_ms_api.model.Item;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record UpdateItemRequest(
        @NotNull(message = "arName can't be null")
        String arName ,
        @NotNull(message = "enName can't be null")
        String enName,
        String barcode,
        @NotNull( message = "category is required")
        Category category
) {
        public void mapUpdatedItem(Item item){
            item.setArName(this.arName);
            item.setEnName(this.enName);
            item.setBarcode(this.barcode);
            item.setCategory(this.category);
        }
}
