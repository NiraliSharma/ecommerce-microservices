package com.product_service.demo.controller;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.product_service.demo.dto.ProductDTO;
import com.product_service.demo.model.Product;
import com.product_service.demo.repository.ProductRepository;
import com.product_service.demo.service.ProductInventoryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

	private final ProductRepository productRepository;
	private final ProductInventoryService inventoryService;
	
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ResponseEntity<Map<String, Object>> createProduct(@RequestBody ProductDTO productDto) {
		log.info("--- strt---"+productDto.name());
		Product product = Product.builder()
                .name(productDto.name())
                .description(productDto.description())
                .price(productDto.price())
                .build();
		log.info("--- b4 product save ---");
        productRepository.save(product);
        log.info("--- aft product save ---");
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Product created successfully");
        response.put("productId", product.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
	
	@GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Map<String, Object>> getAllProducts() {
		log.info("--- getAllProducts called---");
		List<Product> products = productRepository.findAll();
        Map<String, Object> response = new HashMap<>();
        response.put("count", products.size());
        response.put("products", products);
        return ResponseEntity.ok(response);
    }
	
	@GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Map<String, Object>> getProductById(@PathVariable Long id) {
        // findById returns an Optional. We use orElseThrow to handle the 404 case.
		Product product =  productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, 
                        "Product not found with id: " + id
                ));
        Map<String, Object> response = new HashMap<>();
        response.put("product", product);
        return ResponseEntity.ok(response);
    }
	
	
	// calling inventory service
	@GetMapping("/{productId}/inventory")
    public Mono<ResponseEntity<Map<String, Object>>> getInventory(@PathVariable Long productId) {
        return inventoryService.getInventoryByProductId(productId)
        		.map(data -> ResponseEntity.ok(data)) // wrap in 200OK
        		.defaultIfEmpty(ResponseEntity.notFound().build()); // Handle empty response
    }

    @GetMapping("/{productId}/in-stock/{qty}")
    public Mono<ResponseEntity<Map<String, Object>>> checkStock(@PathVariable Long productId, @PathVariable int qty) {
        return inventoryService.checkStock(productId, qty)
        		.map(data -> ResponseEntity.ok(data)) // wrap in 200OK
        		.defaultIfEmpty(ResponseEntity.notFound().build()); // Handle empty response
    }
}
