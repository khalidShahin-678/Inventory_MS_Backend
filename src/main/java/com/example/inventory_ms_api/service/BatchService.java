package com.example.inventory_ms_api.service;

import com.example.inventory_ms_api.dto.BatchRequest;
import com.example.inventory_ms_api.dto.BatchResponse;
import com.example.inventory_ms_api.dto.BatchSummaryResponse;
import com.example.inventory_ms_api.dto.TransactionRequest;
import com.example.inventory_ms_api.exception.BatchNotFoundException;
import com.example.inventory_ms_api.exception.ItemNotFoundException;
import com.example.inventory_ms_api.model.Batch;
import com.example.inventory_ms_api.model.Item;
import com.example.inventory_ms_api.model.Type;
import com.example.inventory_ms_api.repository.BatchRepository;
import com.example.inventory_ms_api.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BatchService {

    private final BatchRepository batchRepository;
    private final ItemRepository itemRepository;
    private final TransactionService transactionService;

    public BatchService(BatchRepository batchRepository , ItemRepository itemRepository , TransactionService transactionService) {
        this.batchRepository = batchRepository;
        this.itemRepository = itemRepository;
        this.transactionService = transactionService;
    }

    @Transactional
    public BatchResponse create(BatchRequest batchRequest){
        // id , requiredQuantity
        // prevent repeating IDs
        Map<Long,Long> requests = new HashMap<>();
        batchRequest.transactionBatchRequestsList().forEach(request->{
            requests.merge(request.itemId(), request.transactionQuantity(), Long::sum);
        });

        List<Long> ids = new ArrayList<>(requests.keySet()).stream().sorted().toList();
        // Bring Items from database
        List<Item> items = itemRepository.findAllByIdForUpdate(ids);

        if(items.size() != ids.size())
            throw new ItemNotFoundException("There is invalid id in the List");

        // Create the Batch
        Batch batch = new Batch();
        batch.setType(batchRequest.type());

        batch = batchRepository.save(batch);

        Type batchType = batch.getType();

        for(Item item : items) {
            // Create transaction request
            Long quantity = requests.get(item.getId());
            TransactionRequest tRequest = new TransactionRequest(item , batch ,quantity);


            switch (batchType){
                case ADD -> batch.getTransactions().add(transactionService.add(tRequest));
                case WITHDRAW -> batch.getTransactions().add(transactionService.withdraw(tRequest));
                case ADJUST -> batch.getTransactions().add(transactionService.adjust(tRequest));
            }
        }

        return new BatchResponse(batch);
    }

    @Transactional(readOnly = true)
    public List<BatchSummaryResponse> findAll(){
        return batchRepository.findAll().stream().map(BatchSummaryResponse::new).toList();
    }

    @Transactional(readOnly = true)
    public BatchResponse findById(Long id){
        return batchRepository.findById(id)
                .map(BatchResponse::new)
                .orElseThrow(()-> new BatchNotFoundException("No Batch found with id : " + id));
    }

}
