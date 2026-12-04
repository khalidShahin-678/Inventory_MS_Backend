package com.example.inventory_ms_api.controller;


import com.example.inventory_ms_api.dto.BatchRequest;
import com.example.inventory_ms_api.dto.BatchResponse;
import com.example.inventory_ms_api.dto.BatchSummaryResponse;
import com.example.inventory_ms_api.service.BatchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/batches")

@CrossOrigin(origins = "http://localhost:3000")
public class BatchController {

    private final BatchService batchService;

    public BatchController(BatchService batchService) {
        this.batchService = batchService;
    }

    @GetMapping
    public List<BatchSummaryResponse> findAll(){
        return batchService.findAll();
    }

    @GetMapping("/{id}")
    public BatchResponse findById (@PathVariable Long id){
        return batchService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BatchResponse create(@RequestBody @Valid BatchRequest request){
        return batchService.create(request);
    }

}
