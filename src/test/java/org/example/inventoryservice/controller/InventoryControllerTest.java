package org.example.inventoryservice.controller;

import tools.jackson.databind.ObjectMapper;
import org.example.inventoryservice.model.Inventory;
import org.example.inventoryservice.service.InventoryNotFoundException;
import org.example.inventoryservice.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventoryController.class)
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InventoryService inventoryService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getByProductId_returns200_whenFound() throws Exception {
        UUID productId = UUID.randomUUID();
        Inventory inventory = Inventory.builder()
                .id(UUID.randomUUID())
                .productId(productId)
                .productName("Test Product")
                .stock(50)
                .build();

        when(inventoryService.getByProductId(productId)).thenReturn(inventory);

        mockMvc.perform(get("/api/inventory/{productId}", productId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(productId.toString()))
                .andExpect(jsonPath("$.productName").value("Test Product"))
                .andExpect(jsonPath("$.stock").value(50));
    }

    @Test
    void getByProductId_returns404_whenNotFound() throws Exception {
        UUID productId = UUID.randomUUID();
        String errorMessage = "Inventory not found for product: " + productId;

        when(inventoryService.getByProductId(productId))
                .thenThrow(new InventoryNotFoundException(errorMessage));

        mockMvc.perform(get("/api/inventory/{productId}", productId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value(errorMessage));
    }
}
