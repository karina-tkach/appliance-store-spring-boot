package com.appliances.order.dto;

import com.appliances.order.model.OrderStatus;
import com.appliances.order.model.PaymentMethod;
import com.appliances.shipment_details.dto.ShipmentDetailsDto;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Data
public class OrderDto {
    private Long id;
    private LocalDate orderDate;
    private BigDecimal totalAmount;
    private OrderStatus orderStatus;
    private Set<OrderItemDto> orderItems;
    private ShipmentDetailsDto shipmentDetails;
    private String email;
    private PaymentMethod paymentMethod;
}
