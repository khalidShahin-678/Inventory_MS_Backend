package com.example.inventory_ms_api.dto;

import com.example.inventory_ms_api.model.Batch;
import com.example.inventory_ms_api.model.Item;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record TransactionBatchRequest(
        @NotNull(message = "Id is required")
        Long itemId ,
        @NotNull(message = "Quantity is required")
        @PositiveOrZero(message = "Quantity must be positive or zero")
        Long transactionQuantity
) {
}
