package com.appliances.cart.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Set;

@Data
public class CartDto {
    private Long id;
    private Set<CartRowDto> cartRowSet;
    private BigDecimal totalCartAmount;
}

