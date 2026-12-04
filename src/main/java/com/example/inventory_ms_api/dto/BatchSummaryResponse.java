package com.example.inventory_ms_api.dto;

import com.example.inventory_ms_api.model.Batch;
import com.example.inventory_ms_api.model.Type;

import java.time.LocalDateTime;

public record BatchSummaryResponse(
        Long id ,
        Type type,
        LocalDateTime createdAt
) {
    public BatchSummaryResponse(Batch batch){
        this(
                batch.getId(),
                batch.getType(),
                batch.getCreatedAt()
        );
    }
}
