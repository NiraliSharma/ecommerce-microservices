package com.inventory_service.demo.service;

import com.inventory_service.demo.dto.InventoryDTO;
import com.inventory_service.demo.model.Inventory;
import com.inventory_service.demo.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository repo;

    public Inventory addInventory(InventoryDTO dto) {

        Inventory inventory = Inventory.builder()
                .productId(dto.productId())
                .quantity(dto.quantity())
                .build();

        return repo.save(inventory);
    }

    public Inventory getInventoryByProductId(Long productId) {
        return repo.findByProductId(productId);
    }

    public boolean isInStock(Long productId, int requiredQty) {
        Inventory inv = repo.findByProductId(productId);
        return inv != null && inv.getQuantity() >= requiredQty;
    }
}
