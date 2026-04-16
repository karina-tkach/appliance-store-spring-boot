package com.appliances.cart.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartRowDto {
    private Long id;
    private Long applianceId;
    private String applianceName;
    private String applianceImage;
    private BigDecimal price;
    private Integer quantity;
    private Integer quantityAvailable;
    private BigDecimal totalAmount;
}

