package com.example.inventory_ms_api.service;

import com.example.inventory_ms_api.dto.TransactionRequest;
import com.example.inventory_ms_api.exception.InsufficientInventoryStock;
import com.example.inventory_ms_api.exception.TransactionNotFoundException;
import com.example.inventory_ms_api.model.Batch;
import com.example.inventory_ms_api.model.Item;
import com.example.inventory_ms_api.model.Transaction;
import com.example.inventory_ms_api.model.Type;
import com.example.inventory_ms_api.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    private Transaction createTransaction(Item item , Batch batch , Type type){
        Transaction transaction = new Transaction();
        transaction.setItem(item);
        transaction.setType(type);
        transaction.setBatch(batch);
        transaction.setQuantityBefore(item.getQuantity());

        return transaction;
    }

    public Transaction add (TransactionRequest request){

        Item item = request.item();
        Long quantity = request.transactionQuantity();

        Transaction transaction = createTransaction(
            item,
            request.batch(),
            Type.ADD
        );


        transaction.setQuantity(quantity);

        // Add logic
        item.setQuantity(
                item.getQuantity() + quantity
        );
        transaction.setQuantityAfter(item.getQuantity());

        return transactionRepository.save(transaction);
    }

    public Transaction withdraw(TransactionRequest request){
        Item item = request.item();
        Long quantity = request.transactionQuantity();

        Transaction transaction = createTransaction(
                item,
                request.batch(),
                Type.WITHDRAW
        );

        // Check stock quantity
        if(request.transactionQuantity() > item.getQuantity())
            throw new InsufficientInventoryStock("Insufficient inventory stock | Item id : " + request.item().getId());

        transaction.setQuantity(quantity);
        // Withdraw logic
        item.setQuantity(
                item.getQuantity() - quantity
        );
        transaction.setQuantityAfter(item.getQuantity());

        return transactionRepository.save(transaction);
    }


    public Transaction adjust (TransactionRequest request){
        Item item = request.item();
        Long quantity = request.transactionQuantity();

        Transaction transaction = createTransaction(
                item,
                request.batch(),
                Type.ADJUST
        );

        transaction.setQuantityAfter(
                quantity
        );
        // Adjust logic (quantity equal to differ between after and before)
        transaction.setQuantity(
                Math.abs(transaction.getQuantityAfter() - transaction.getQuantityBefore())
        );
        item.setQuantity(quantity);

        return transactionRepository.save(transaction);
    }



    public List<Transaction> findByBatchId(Long batchId){
        return transactionRepository.findByBatch_Id(batchId);
    }

    public Transaction findById (Long id){
        return transactionRepository.findById(id)
                .orElseThrow(()-> new TransactionNotFoundException("No transactions for Id:" + id));
    }

    public List<Transaction> findByItemId(Long itemId){
        return transactionRepository.findByItem_Id(itemId);
    }



}
