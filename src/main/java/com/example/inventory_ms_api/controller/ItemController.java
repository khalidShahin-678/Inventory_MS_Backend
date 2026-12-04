package com.example.inventory_ms_api.controller;


import com.example.inventory_ms_api.dto.CreateItemRequest;
import com.example.inventory_ms_api.dto.ItemResponse;
import com.example.inventory_ms_api.dto.UpdateItemRequest;
import com.example.inventory_ms_api.model.Category;
import com.example.inventory_ms_api.model.Item;
import com.example.inventory_ms_api.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/items")

@CrossOrigin(origins = "http://localhost:3000")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public List<ItemResponse> findAll(){
        return itemService.findAll();
    }

    @GetMapping("/{id}")
    public ItemResponse findById(@PathVariable Long id){
        return itemService.findById(id);
    }

    @GetMapping("/barcode/{barcode}")
    public ItemResponse findByBarcode(@PathVariable String barcode){
        return itemService.findByBarcode(barcode);
    }

    @GetMapping("/category/{category}")
    public List<ItemResponse> findByCategory (@PathVariable Category category){
        return itemService.findByCategory(category);
    }

    @GetMapping("/name/{name}")
    public List<ItemResponse> findByName(@PathVariable String name){
        return itemService.findByName(name);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse create(@RequestBody @Valid CreateItemRequest request){
        return itemService.create(request);
    }

    @PutMapping("/{id}")
    public ItemResponse update (@PathVariable Long id , @RequestBody @Valid UpdateItemRequest request){
        return itemService.update(id,request);
    }


}
