package com.ecommerce.order.dto;


import com.ecommerce.order.model.Product;
import com.ecommerce.order.model.User;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class CartItemResponse {
    private Long id;
    private User user;
    private Product product;
    private Integer quantity;
    private BigDecimal price;
}
