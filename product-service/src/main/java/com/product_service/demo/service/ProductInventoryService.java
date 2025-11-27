package com.product_service.demo.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@Service
public class ProductInventoryService {

    private final WebClient inventoryWebClient;

    @Autowired
    public ProductInventoryService(WebClient inventoryWebClient) {
        this.inventoryWebClient = inventoryWebClient;
    }

    /**
     * Get inventory details by productId
     */
    public Mono<Map<String, Object>> getInventoryByProductId(Long productId) {
        return inventoryWebClient.get()
                .uri("/inventory/product/{productId}", productId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {});
    }

    /**
     * Check if a product is in stock
     */
    public Mono<Map<String, Object>> checkStock(Long productId, int quantity) {
        return inventoryWebClient.get()
                .uri("/inventory/in-stock/{productId}/{qty}", productId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {});
    }
        		
}
