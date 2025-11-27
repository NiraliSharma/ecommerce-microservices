package com.inventory_service.demo.controller;

import com.inventory_service.demo.dto.InventoryDTO;
import com.inventory_service.demo.model.Inventory;
import com.inventory_service.demo.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService service;

    @PostMapping
    public ResponseEntity<Map<String, Object>> createInventory(@RequestBody InventoryDTO dto) {

        Inventory inv = service.addInventory(dto);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Inventory added successfully");
        response.put("inventoryId", inv.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<Map<String, Object>> getInventoryByProductId(@PathVariable Long productId) {

        Inventory inv = service.getInventoryByProductId(productId);

        if (inv == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No inventory found for productId " + productId));
        }

        return ResponseEntity.ok(Map.of(
                "productId", inv.getProductId(),
                "quantity", inv.getQuantity()
        ));
    }

    @GetMapping("/in-stock/{productId}/{qty}")
    public ResponseEntity<Map<String, Object>> checkStock(
            @PathVariable Long productId,
            @PathVariable int qty
    ) {

        boolean inStock = service.isInStock(productId, qty);

        return ResponseEntity.ok(Map.of(
                "productId", productId,
                "requestedQty", qty,
                "inStock", inStock
        ));
    }
}
