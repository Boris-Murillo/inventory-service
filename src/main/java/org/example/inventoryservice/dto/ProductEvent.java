package org.example.inventoryservice.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ProductEvent {

    private String eventType;
    private UUID productId;
    private String name;
    private BigDecimal price;
    private Integer stock;
    private String category;
    private String brand;
    private LocalDateTime occurredAt;
}
