package com.example.inventory_ms_api.repository;


import com.example.inventory_ms_api.model.Category;
import com.example.inventory_ms_api.model.Item;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository  extends JpaRepository<Item,Long> {

    // exist by
     boolean existsByArNameIgnoreCase(String arName);
     boolean existsByEnNameIgnoreCase(String enName);
     boolean existsByBarcode(String barcode);

    // find by
     Optional<Item> findByArNameIgnoreCase(String arName);
     Optional<Item> findByEnNameIgnoreCase(String enName);
     List<Item> findByArNameContainingIgnoreCaseOrEnNameContainingIgnoreCase(String arName, String enName);
     List<Item> findByCategory(Category category);
     Optional<Item> findByBarcode(String barcode);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Item i WHERE i.id IN :ids ORDER BY i.id")
     List<Item> findAllByIdForUpdate(List<Long> ids);
}
