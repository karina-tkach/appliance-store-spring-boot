package com.appliances.order.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemDto {
    private Long id;
    private Long applianceId;
    private String applianceName;
    private String applianceImage;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal totalAmount;
}
