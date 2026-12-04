package com.example.inventory_ms_api.dto;

import com.example.inventory_ms_api.model.Batch;
import com.example.inventory_ms_api.model.Transaction;
import com.example.inventory_ms_api.model.Type;

import java.time.LocalDateTime;
import java.util.List;

public record BatchResponse(
        Long batchId,
        Type type,
        List<TransactionResponse> transactions,
        LocalDateTime createdAt
) {

    public BatchResponse (Batch batch){
        this(
                batch.getId(),
                batch.getType(),
                batch.getTransactions().stream().map(TransactionResponse::new).toList(),
                batch.getCreatedAt()
        );
    }
}
