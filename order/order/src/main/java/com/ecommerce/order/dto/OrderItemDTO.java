package com.ecommerce.order.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemDTO {
    private Long id;
    private String productId;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;
}
