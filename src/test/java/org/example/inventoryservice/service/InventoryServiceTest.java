package org.example.inventoryservice.service;

import org.example.inventoryservice.dto.ProductEvent;
import org.example.inventoryservice.model.Inventory;
import org.example.inventoryservice.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private UUID productId;
    private ProductEvent productEvent;
    private Inventory inventory;

    @BeforeEach
    void setUp() {
        productId = UUID.randomUUID();

        productEvent = new ProductEvent();
        productEvent.setProductId(productId);
        productEvent.setName("Test Product");
        productEvent.setStock(100);

        inventory = Inventory.builder()
                .id(UUID.randomUUID())
                .productId(productId)
                .productName("Test Product")
                .stock(100)
                .build();
    }

    // --- initStock ---

    @Test
    void initStock_createsInventory_whenProductDoesNotExist() {
        when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.empty());
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(inventory);

        inventoryService.initStock(productEvent);

        verify(inventoryRepository).save(argThat(inv ->
                inv.getProductId().equals(productId) &&
                inv.getProductName().equals("Test Product") &&
                inv.getStock() == 100
        ));
    }

    @Test
    void initStock_doesNothing_whenProductAlreadyExists() {
        when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(inventory));

        inventoryService.initStock(productEvent);

        verify(inventoryRepository, never()).save(any());
    }

    // --- updateStock ---

    @Test
    void updateStock_updatesStockAndName() {
        productEvent.setStock(200);
        productEvent.setName("Updated Product");
        when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(inventory));
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(inventory);

        inventoryService.updateStock(productEvent);

        verify(inventoryRepository).save(argThat(inv ->
                inv.getStock() == 200 &&
                inv.getProductName().equals("Updated Product")
        ));
    }

    @Test
    void updateStock_throws_whenInventoryNotFound() {
        when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inventoryService.updateStock(productEvent))
                .isInstanceOf(InventoryNotFoundException.class)
                .hasMessageContaining(productId.toString());
    }

    // --- removeStock ---

    @Test
    void removeStock_deletesInventory_whenExists() {
        when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(inventory));

        inventoryService.removeStock(productEvent);

        verify(inventoryRepository).delete(inventory);
    }

    @Test
    void removeStock_doesNothing_whenInventoryNotFound() {
        when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.empty());

        inventoryService.removeStock(productEvent);

        verify(inventoryRepository, never()).delete(any());
    }

    // --- getByProductId ---

    @Test
    void getByProductId_returnsInventory_whenExists() {
        when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(inventory));

        Inventory result = inventoryService.getByProductId(productId);

        assertThat(result).isEqualTo(inventory);
    }

    @Test
    void getByProductId_throws_whenNotFound() {
        when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inventoryService.getByProductId(productId))
                .isInstanceOf(InventoryNotFoundException.class)
                .hasMessageContaining(productId.toString());
    }
}
