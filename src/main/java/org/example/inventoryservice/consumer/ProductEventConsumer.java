package org.example.inventoryservice.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.inventoryservice.config.RabbitMQConfig;
import org.example.inventoryservice.dto.ProductEvent;
import org.example.inventoryservice.service.InventoryService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductEventConsumer {

    private final InventoryService inventoryService;

    @RabbitListener(queues = RabbitMQConfig.INVENTORY_QUEUE)
    public void onProductEvent(ProductEvent event) {
        log.info("Received event [{}] for product {}", event.getEventType(), event.getProductId());

        switch (event.getEventType()) {
            case "CREATED" -> inventoryService.initStock(event);
            case "UPDATED" -> inventoryService.updateStock(event);
            case "DELETED" -> inventoryService.removeStock(event);
            default -> log.warn("Unknown event type: {}", event.getEventType());
        }
    }
}
