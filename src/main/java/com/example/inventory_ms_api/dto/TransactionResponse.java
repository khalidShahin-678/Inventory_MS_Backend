package com.example.inventory_ms_api.dto;

import com.example.inventory_ms_api.model.Transaction;
import com.example.inventory_ms_api.model.Type;

public record TransactionResponse(
        Long id ,
        Long itemId,
        Long batchId,
        Long transactionQuantity,
        Long quantityBefore,
        Long quantityAfter,
        Type type
) {
    public TransactionResponse (Transaction transaction){
        this(
          transaction.getId(),
          transaction.getItem().getId(),
          transaction.getBatch().getId(),
          transaction.getQuantity(),
          transaction.getQuantityBefore(),
          transaction.getQuantityAfter(),
          transaction.getType()
        );
    }
}
