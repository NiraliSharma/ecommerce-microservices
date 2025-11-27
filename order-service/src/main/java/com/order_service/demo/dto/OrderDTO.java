package com.order_service.demo.dto;

import java.math.BigDecimal;

public record OrderDTO(String skuCode, BigDecimal price, Integer quantity) {}