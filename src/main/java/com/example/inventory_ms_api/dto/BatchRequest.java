package com.example.inventory_ms_api.dto;

import com.example.inventory_ms_api.model.Type;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record BatchRequest(
        @NotNull(message = "Type is required")
        Type type,
        @NotNull(message = "Transaction Requests is required")
        @Valid
        List<TransactionBatchRequest> transactionBatchRequestsList
) {
}
