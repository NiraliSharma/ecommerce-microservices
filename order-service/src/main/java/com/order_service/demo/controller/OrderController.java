package com.order_service.demo.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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

import com.order_service.demo.dto.OrderDTO;
import com.order_service.demo.model.Order;
import com.order_service.demo.repository.OrderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderRepository orderRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Map<String, Object>> placeOrder(@RequestBody OrderDTO orderRequest) {
    	log.info("--- strt---"+orderRequest.skuCode());
        Order order = new Order();
        order.setOrderNumber(UUID.randomUUID().toString());
        order.setSkuCode(orderRequest.skuCode());
        order.setPrice(orderRequest.price());
        order.setQuantity(orderRequest.quantity());

        orderRepository.save(order);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Order created successfully");
        response.put("orderId", order.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Map<String, Object>> getAllOrders() {
    	log.info("--- get all orders ---");
    	 List<Order> orders = orderRepository.findAll();
    	 Map<String, Object> response = new HashMap<>();
         response.put("count", orders.size());
         response.put("orders", orders);
         log.info("--- get all orders END ---");
         return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Map<String, Object>> getOrderById(@PathVariable Long id) {
    	log.info("--- get order by id ---");
        // findById returns an Optional. We use orElseThrow to handle the 404 case.
        Order order =  orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, 
                        "Order not found with id: " + id
                ));
        Map<String, Object> response = new HashMap<>();
        response.put("order", order);
        return ResponseEntity.ok(response);
    }
    
}