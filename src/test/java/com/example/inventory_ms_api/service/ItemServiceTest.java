package com.example.inventory_ms_api.service;

import com.example.inventory_ms_api.dto.CreateItemRequest;
import com.example.inventory_ms_api.dto.ItemResponse;
import com.example.inventory_ms_api.exception.ItemAlreadyExistException;
import com.example.inventory_ms_api.exception.ItemNotFoundException;
import com.example.inventory_ms_api.model.Category;
import com.example.inventory_ms_api.model.Item;
import com.example.inventory_ms_api.repository.ItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private ItemService itemService;

    @Test
    void shouldCreateItemSuccessfully(){
        // Arrange
        CreateItemRequest request = new CreateItemRequest(
                "كونجستال اقراص",
                "Congestal Tabs",
                "909099",
                50L,
                Category.TAB
        );

        when(itemRepository.existsByArNameIgnoreCase("كونجستال اقراص")).thenReturn(false);
        when(itemRepository.existsByEnNameIgnoreCase("Congestal Tabs")).thenReturn(false);
        when(itemRepository.existsByBarcode("909099")).thenReturn(false);
        when(itemRepository.save(any(Item.class))).thenAnswer(response ->{
            Item item = response.getArgument(0);
            item.setId(1L);
            return item;
        });

        // Act
        ItemResponse response = itemService.create(request);

        // Assert
        assertNotNull(response);
        assertEquals("كونجستال اقراص", response.arName());
        assertEquals("Congestal Tabs" , response.enName());
        assertEquals("909099" , response.barcode());

        // Verify
        verify(itemRepository).save(any(Item.class));
    }


    @Test
    public void shouldCreateItemSuccessfullyWhenBarcodeIsNull(){
        // Arrange
        CreateItemRequest request = new CreateItemRequest(
                "كونحستال اقراص",
                "Congestal tabs",
                null ,
                14L,
                Category.TAB
        );

        when(itemRepository.existsByArNameIgnoreCase("كونحستال اقراص")).thenReturn(false);
        when(itemRepository.existsByEnNameIgnoreCase("Congestal tabs")).thenReturn(false);
//        when(itemRepository.existsByBarcode(null)).thenReturn(false);
        when(itemRepository.save(any(Item.class))).thenAnswer(response -> {
            Item item = response.getArgument(0);
            item.setId(1L);
            return item;
        });

        // Act
        ItemResponse response  = itemService.create(request);

        assertNotNull(response);
        assertEquals("كونحستال اقراص", response.arName());
        assertEquals("Congestal tabs" , response.enName());
        assertNull(null , response.barcode());

        verify(itemRepository,never()).existsByBarcode(any(String.class));
        verify(itemRepository).save(any(Item.class));
    }



    @Test
    void shouldThrowExceptionArNameAlreadyExist(){
        // Arrange
        CreateItemRequest request = new CreateItemRequest(
                "كونجستال اقراص",
                "Congestal Tabs",
                "909099",
                50L,
                Category.TAB
        );

        when(itemRepository.existsByArNameIgnoreCase("كونجستال اقراص")).thenReturn(true);

        // Assert
        assertThrows(ItemAlreadyExistException.class , ()->itemService.create(request));
        // Verify
        verify(itemRepository, never()).save(any(Item.class));
    }

    @Test
    void shouldThrowExceptionEnNameAlreadyExist(){
        // Arrange
        CreateItemRequest request = new CreateItemRequest(
                "كونجستال اقراص",
                "Congestal Tabs",
                "909099",
                50L,
                Category.TAB
        );

        when(itemRepository.existsByEnNameIgnoreCase("Congestal Tabs")).thenReturn(true);

        // Assert
        assertThrows(ItemAlreadyExistException.class , ()->itemService.create(request));
        // Verify
        verify(itemRepository, never()).save(any(Item.class));
    }

    @Test
    void shouldThrowExceptionBarcodeAlreadyExist(){
        // Arrange
        CreateItemRequest request = new CreateItemRequest(
                "كونجستال اقراص",
                "Congestal Tabs",
                "909099",
                50L,
                Category.TAB
        );

        when(itemRepository.existsByBarcode("909099")).thenReturn(true);

        // Assert
        assertThrows(ItemAlreadyExistException.class , ()-> itemService.create(request));
        // Verify
        verify(itemRepository, never()).save(any(Item.class));
    }

    @Test
    void shouldThrowExceptionItemNotFoundWithId(){
        // Arrange

        when(itemRepository.findById(1L))
                .thenReturn(Optional.empty());

        // Assert

        assertThrows(ItemNotFoundException.class , ()-> itemService.findById(1L));

    }

    @Test
    void shouldThrowExceptionItemNotFoundWithName(){
        // Arrange

        when(itemRepository.findByArNameContainingIgnoreCaseOrEnNameContainingIgnoreCase("Congestal" , "Congestal"))
                .thenReturn(List.of());

        // Assert

        assertThrows(ItemNotFoundException.class , ()-> itemService.findByName("Congestal"));

    }

    @Test
    void shouldThrowExceptionItemNotFoundWithBarcode(){
        // Arrange

        when(itemRepository.findByBarcode("909099"))
                .thenReturn(Optional.empty());

        // Assert

        assertThrows(ItemNotFoundException.class , ()-> itemService.findByBarcode("909099"));

    }

    @Test
    void shouldThrowExceptionItemNotFoundWithCategory(){
        // Arrange

        when(itemRepository.findByCategory(Category.TAB))
                .thenReturn(List.of());

        // Assert

        assertThrows(ItemNotFoundException.class , ()-> itemService.findByCategory(Category.TAB));

    }




}
