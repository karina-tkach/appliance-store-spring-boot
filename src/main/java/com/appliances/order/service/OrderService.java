package com.appliances.order.service;

import com.appliances.order.dto.OrderDto;
import com.appliances.order.model.OrderStatus;
import com.appliances.order.model.PaymentMethod;
import jakarta.mail.MessagingException;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.List;

public interface OrderService {
    OrderDto createOrder(Long userId, PaymentMethod paymentMethod) throws MessagingException, UnsupportedEncodingException;
    BigDecimal validateOrderAndGetTotalPrice(Long userId);
    void deleteOrder(Long userId, Long orderId);
    OrderDto updateOrderStatus(Long orderId, OrderStatus orderStatus) throws MessagingException, UnsupportedEncodingException;
    List<OrderDto> getAllOrders(int pageNumber, int pageSize);
    long getAllOrdersRowsCount();
    List<OrderDto> getAllOrdersByUserId(Long userId, int pageNumber, int pageSize);
    long getAllOrdersCountByUserId(Long userId);
    OrderDto getOrderById(Long id);
}
