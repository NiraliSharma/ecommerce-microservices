package com.product_service.demo.dto;

import java.math.BigDecimal;

public record ProductDTO(String name, String description, BigDecimal price) {}
