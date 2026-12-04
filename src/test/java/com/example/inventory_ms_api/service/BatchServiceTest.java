package com.example.inventory_ms_api.service;


import com.example.inventory_ms_api.dto.*;
import com.example.inventory_ms_api.exception.InsufficientInventoryStock;
import com.example.inventory_ms_api.exception.ItemNotFoundException;
import com.example.inventory_ms_api.model.Batch;
import com.example.inventory_ms_api.model.Item;
import com.example.inventory_ms_api.model.Transaction;
import com.example.inventory_ms_api.model.Type;
import com.example.inventory_ms_api.repository.BatchRepository;
import com.example.inventory_ms_api.repository.ItemRepository;
import com.example.inventory_ms_api.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

public class BatchServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private TransactionService transactionService;

    @Mock
    private BatchRepository batchRepository;

    @InjectMocks
    private BatchService batchService;


    private Item createItem(Long id,Long quantity){
        Item item = new Item();
        item.setQuantity(quantity);
        item.setId(id);
        return item;
    }
    @Test
    public void shouldCreateBatchSuccessfullyType_ADD(){
        // Arrange
        List<TransactionBatchRequest> transactionsRequest = new ArrayList<>();
        transactionsRequest.add(new TransactionBatchRequest(1L,33L));
        transactionsRequest.add(new TransactionBatchRequest(2L,3L));
        transactionsRequest.add(new TransactionBatchRequest(4L,54L));
        transactionsRequest.add(new TransactionBatchRequest(8L,12L));


        BatchRequest batchRequest = new BatchRequest(Type.ADD,transactionsRequest);

        when(itemRepository.findAllByIdForUpdate(transactionsRequest.stream().map(TransactionBatchRequest::itemId).toList())).thenAnswer(response ->{
            List<Item> items = new ArrayList<>();
            List<Long> ids = response.getArgument(0);
            ids.forEach(id ->{
                Item item = new Item();
                item.setId(id);
                item.setQuantity(100L);
                items.add(item);
            });
            return items;
        });

        when(transactionService.add(any(TransactionRequest.class))).thenAnswer(response ->{
            TransactionRequest request = response.getArgument(0);
            Transaction transaction = new Transaction();
            transaction.setType(request.batch().getType());
            transaction.setBatch(request.batch());
            transaction.setItem(request.item());
            transaction.setQuantityBefore(request.item().getQuantity());
            transaction.setQuantity(request.transactionQuantity());
            transaction.setQuantityAfter(request.transactionQuantity() + request.item().getQuantity());
            return transaction;
        });

        when(batchRepository.save(any(Batch.class))).thenAnswer(response->{
            Batch batch = response.getArgument(0);
            batch.setId(1L);
            return batch;
        });


        // Act
        BatchResponse response = batchService.create(batchRequest);


        // Assert
        assertEquals(4, response.transactions().size());
        assertEquals(Type.ADD , response.type());
        // verify

        ArgumentCaptor<TransactionRequest> captor = ArgumentCaptor.forClass(TransactionRequest.class);
        verify(transactionService , times(4)).add(captor.capture());

        List<TransactionRequest> requests = captor.getAllValues();

        assertEquals(33L , requests.get(0).transactionQuantity());
        assertEquals(3L , requests.get(1).transactionQuantity());
        assertEquals(54L , requests.get(2).transactionQuantity());
        assertEquals(12L, requests.get(3).transactionQuantity());


        verify(batchRepository).save(any(Batch.class));
        verify(transactionService, never()).withdraw(any(TransactionRequest.class));
        verify(transactionService ,never()).adjust(any(TransactionRequest.class));
    }

    @Test
    public void shouldCreateBatchSuccessfullyType_ADJUST(){
        // Arrange
        BatchRequest batchRequest = new BatchRequest(Type.ADJUST , List.of(new TransactionBatchRequest(1L,4L)));

        when(itemRepository.findAllByIdForUpdate(List.of(1L))).thenAnswer(response ->{
            Item item = new Item();
            List<Long> id = response.getArgument(0);
            item.setId(id.getFirst());
            item.setQuantity(100L);
            return List.of(item);
        });

        when(transactionService.adjust(any(TransactionRequest.class))).thenAnswer(response ->{
            TransactionRequest request = response.getArgument(0);
            Transaction transaction = new Transaction();
            transaction.setType(request.batch().getType());
            transaction.setBatch(request.batch());
            transaction.setItem(request.item());
            transaction.setQuantityBefore(request.item().getQuantity());
            transaction.setQuantity(Math.abs(request.transactionQuantity() - request.item().getQuantity()));
            transaction.setQuantityAfter(request.transactionQuantity());
            return transaction;
        });

        when(batchRepository.save(any(Batch.class))).thenAnswer(response->{
            Batch batch = response.getArgument(0);
            batch.setId(1L);
            return batch;
        });


        // Act
        BatchResponse response = batchService.create(batchRequest);


        // Assert
        assertEquals(1,response.transactions().size());
        assertEquals(Type.ADJUST,response.type());
        assertEquals( 4L, response.transactions().getFirst().quantityAfter());

        // Verify
        verify(batchRepository).save(any(Batch.class));

        verify(transactionService , never()).add(any(TransactionRequest.class));
        verify(transactionService , never()).withdraw(any(TransactionRequest.class));

    }

    @Test
    public void shouldCreateBatchSuccessfullyWithDuplicatedItemsType_ADD(){
        // Arrange
        List<TransactionBatchRequest> transactionsRequest = new ArrayList<>();
        transactionsRequest.add(new TransactionBatchRequest(1L,33L));
        transactionsRequest.add(new TransactionBatchRequest(2L,3L));
        transactionsRequest.add(new TransactionBatchRequest(2L,54L));
        transactionsRequest.add(new TransactionBatchRequest(2L,12L));


        BatchRequest batchRequest = new BatchRequest(Type.ADD,transactionsRequest);

        when(itemRepository.findAllByIdForUpdate(transactionsRequest.stream().map(TransactionBatchRequest::itemId).distinct().toList())).thenReturn(
                List.of(
                        createItem(1L , 100L),
                        createItem(2L ,100L)
                )
        );
        when(transactionService.add(any(TransactionRequest.class))).thenAnswer(response ->{
            TransactionRequest request = response.getArgument(0);
            Transaction transaction = new Transaction();
            transaction.setType(request.batch().getType());
            transaction.setBatch(request.batch());
            transaction.setItem(request.item());
            transaction.setQuantityBefore(request.item().getQuantity());
            transaction.setQuantity(request.transactionQuantity());
            transaction.setQuantityAfter(request.transactionQuantity() + request.item().getQuantity());
            return transaction;
        });

        when(batchRepository.save(any(Batch.class))).thenAnswer(response->{
            Batch batch = response.getArgument(0);
            batch.setId(1L);
            return batch;
        });

        ArgumentCaptor<TransactionRequest> captor = ArgumentCaptor.forClass(TransactionRequest.class);

        // Act
        BatchResponse response = batchService.create(batchRequest);

        // Assert

        assertEquals(2, response.transactions().size());
        assertEquals(Type.ADD ,response.type());


        verify(transactionService , times(2)).add(captor.capture());
        List<TransactionRequest> requests = captor.getAllValues();

        assertEquals(33L , requests.get(0).transactionQuantity());
        assertEquals(69L , requests.get(1).transactionQuantity());

        assertEquals(133L , response.transactions().get(0).quantityAfter());
        assertEquals(169L , response.transactions().get(1).quantityAfter());

        verify(batchRepository).save(any(Batch.class));
        verify(transactionService , never()).adjust(any(TransactionRequest.class));
        verify(transactionService , never()).withdraw(any(TransactionRequest.class));
    }

    @Test
    public void shouldThrowItemNotFoundExceptionCreateBatch(){
        // Arrange
        List<TransactionBatchRequest> requests = new ArrayList<>();
        requests.add(new TransactionBatchRequest(1L , 4L));
        requests.add(new TransactionBatchRequest(5L ,20L));

        BatchRequest request = new BatchRequest(Type.ADD , requests);

        when(itemRepository.findAllByIdForUpdate(List.of(1L,5L))).thenReturn(List.of(createItem(1L , 100L)));

        // Act
        assertThrows(ItemNotFoundException.class, ()-> batchService.create(request));

        verify(batchRepository,never()).save(any(Batch.class));
        verify(transactionService , never()).adjust(any(TransactionRequest.class));
        verify(transactionService , never()).add(any(TransactionRequest.class));
        verify(transactionService , never()).withdraw(any(TransactionRequest.class));

    }

    @Test
    public void shouldCreateBatchSuccessfullyType_WITHDRAW(){
        // Arrange
        List<TransactionBatchRequest> requests = new ArrayList<>();
        requests.add(new TransactionBatchRequest(1L , 20L));
        requests.add(new TransactionBatchRequest(3L , 30L));
        requests.add(new TransactionBatchRequest(5L , 40L));
        requests.add(new TransactionBatchRequest(7L , 50L));

        BatchRequest batchRequest = new BatchRequest(Type.WITHDRAW , requests);

        when(itemRepository.findAllByIdForUpdate(List.of(1L,3L,5L,7L))).thenReturn(List.of(
                createItem(1L,20L),
                createItem(3L , 40L),
                createItem(5L,100L),
                createItem(7L,51L)
                ));

        when(transactionService.withdraw(any(TransactionRequest.class))).thenAnswer(response ->{
            TransactionRequest request = response.getArgument(0);
            Transaction transaction = new Transaction();
            transaction.setType(request.batch().getType());
            transaction.setBatch(request.batch());
            transaction.setItem(request.item());
            transaction.setQuantityBefore(request.item().getQuantity());
            transaction.setQuantityAfter(request.item().getQuantity() - request.transactionQuantity());
            transaction.setQuantity(request.transactionQuantity());

            return transaction;
        });

        when(batchRepository.save(any(Batch.class))).thenAnswer(response->{

            Batch batch = response.getArgument(0);
            batch.setId(1L);
            return batch;
        });

        ArgumentCaptor<TransactionRequest> captor = ArgumentCaptor.forClass(TransactionRequest.class);

        // Act

        BatchResponse batchResponse = batchService.create(batchRequest);

        verify(transactionService , times(4)).withdraw(captor.capture());
        verify(batchRepository).save((any(Batch.class)));
        verify(transactionService , never()).adjust(any(TransactionRequest.class));
        verify(transactionService , never()).add(any(TransactionRequest.class));

        assertEquals(Type.WITHDRAW , batchResponse.type());
        assertEquals(4,batchResponse.transactions().size());

        List<TransactionRequest> transactionRequests = captor.getAllValues();

        assertEquals(20L ,transactionRequests.get(0).transactionQuantity());
        assertEquals(30L ,transactionRequests.get(1).transactionQuantity());
        assertEquals(40L ,transactionRequests.get(2).transactionQuantity());
        assertEquals(50L ,transactionRequests.get(3).transactionQuantity());

        assertEquals(1L , batchResponse.transactions().get(0).itemId());
        assertEquals(3L , batchResponse.transactions().get(1).itemId());
        assertEquals(5L , batchResponse.transactions().get(2).itemId());
        assertEquals(7L , batchResponse.transactions().get(3).itemId());
    }
}
