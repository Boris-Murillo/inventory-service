package org.example.inventoryservice.consumer;

import org.example.inventoryservice.dto.ProductEvent;
import org.example.inventoryservice.service.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductEventConsumerTest {

    @Mock
    private InventoryService inventoryService;

    @InjectMocks
    private ProductEventConsumer productEventConsumer;

    private ProductEvent event;

    @BeforeEach
    void setUp() {
        event = new ProductEvent();
        event.setProductId(UUID.randomUUID());
        event.setName("Test Product");
        event.setStock(10);
    }

    @Test
    void onProductEvent_callsInitStock_onCreatedEvent() {
        event.setEventType("CREATED");

        productEventConsumer.onProductEvent(event);

        verify(inventoryService).initStock(event);
        verifyNoMoreInteractions(inventoryService);
    }

    @Test
    void onProductEvent_callsUpdateStock_onUpdatedEvent() {
        event.setEventType("UPDATED");

        productEventConsumer.onProductEvent(event);

        verify(inventoryService).updateStock(event);
        verifyNoMoreInteractions(inventoryService);
    }

    @Test
    void onProductEvent_callsRemoveStock_onDeletedEvent() {
        event.setEventType("DELETED");

        productEventConsumer.onProductEvent(event);

        verify(inventoryService).removeStock(event);
        verifyNoMoreInteractions(inventoryService);
    }

    @Test
    void onProductEvent_doesNotCallService_onUnknownEventType() {
        event.setEventType("UNKNOWN");

        productEventConsumer.onProductEvent(event);

        verifyNoInteractions(inventoryService);
    }
}
