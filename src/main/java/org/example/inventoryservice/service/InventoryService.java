package org.example.inventoryservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.inventoryservice.dto.ProductEvent;
import org.example.inventoryservice.model.Inventory;
import org.example.inventoryservice.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    @Transactional
    public void initStock(ProductEvent event) {
        if (inventoryRepository.findByProductId(event.getProductId()).isPresent()) {
            log.warn("Inventory already exists for product {}", event.getProductId());
            return;
        }

        Inventory inventory = Inventory.builder()
                .productId(event.getProductId())
                .productName(event.getName())
                .stock(event.getStock())
                .build();

        inventoryRepository.save(inventory);
        log.info("Stock initialized for product {} with {} units", event.getProductId(), event.getStock());
    }

    @Transactional
    public void updateStock(ProductEvent event) {
        Inventory inventory = getByProductId(event.getProductId());
        inventory.setStock(event.getStock());
        inventory.setProductName(event.getName());
        inventoryRepository.save(inventory);
        log.info("Stock updated for product {} to {} units", event.getProductId(), event.getStock());
    }

    @Transactional
    public void removeStock(ProductEvent event) {
        inventoryRepository.findByProductId(event.getProductId())
                .ifPresent(inventory -> {
                    inventoryRepository.delete(inventory);
                    log.info("Inventory removed for product {}", event.getProductId());
                });
    }

    public Inventory getByProductId(UUID productId) {
        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException("Inventory not found for product: " + productId));
    }
}
