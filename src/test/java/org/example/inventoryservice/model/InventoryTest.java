package org.example.inventoryservice.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class InventoryTest {

    @Test
    void getAvailable_returnsStockMinusReserved() {
        Inventory inventory = Inventory.builder()
                .productId(UUID.randomUUID())
                .productName("Test Product")
                .stock(100)
                .reserved(30)
                .build();

        assertThat(inventory.getAvailable()).isEqualTo(70);
    }

    @Test
    void getAvailable_returnsFullStock_whenNothingReserved() {
        Inventory inventory = Inventory.builder()
                .productId(UUID.randomUUID())
                .productName("Test Product")
                .stock(50)
                .build();

        assertThat(inventory.getAvailable()).isEqualTo(50);
    }

    @Test
    void getAvailable_returnsZero_whenAllStockReserved() {
        Inventory inventory = Inventory.builder()
                .productId(UUID.randomUUID())
                .productName("Test Product")
                .stock(40)
                .reserved(40)
                .build();

        assertThat(inventory.getAvailable()).isEqualTo(0);
    }
}