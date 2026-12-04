package com.example.inventory_ms_api.repository;

import com.example.inventory_ms_api.model.Batch;
import com.example.inventory_ms_api.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction,Long> {

    public List<Transaction> findByBatch_Id(Long batchId);
    public List<Transaction> findByItem_Id(Long itemId);
}
