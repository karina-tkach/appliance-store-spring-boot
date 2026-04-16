package com.appliances.controllers;

import com.appliances.order.controller.OrderController;
import com.appliances.order.dto.OrderDto;
import com.appliances.order.dto.OrderItemDto;
import com.appliances.order.model.OrderStatus;
import com.appliances.order.model.PaymentMethod;
import com.appliances.order.service.OrderService;
import com.appliances.shipment_details.dto.ShipmentDetailsDto;
import com.appliances.stripe.dto.CheckoutRequest;
import com.appliances.stripe.dto.CheckoutResponse;
import com.appliances.stripe.service.StripeService;
import com.appliances.user.model.Role;
import com.appliances.user.model.User;
import com.appliances.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.LinkedHashSet;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest extends BaseControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private UserService userService;

    @MockBean
    private StripeService stripeService;

    private User user;
    private OrderDto orderDto;

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(1L);
        user.setName("User");
        user.setEmail("user@example.com");
        user.setRole(Role.ROLE_ADMIN);

        OrderItemDto item  = new OrderItemDto();
        item.setId(1L);
        item.setQuantity(1);
        item.setPrice(new BigDecimal("150"));
        item.setApplianceId(1L);
        item.setApplianceImage("image.img");
        item.setApplianceName("Refrigerator");
        item.setPrice(new BigDecimal("150"));
        item.setTotalAmount(new BigDecimal("150"));

        orderDto = new OrderDto();
        orderDto.setId(1L);
        orderDto.setOrderDate(LocalDate.now());
        orderDto.setEmail("user@example.com");
        orderDto.setShipmentDetails(new ShipmentDetailsDto());
        orderDto.setOrderStatus(OrderStatus.PENDING);
        orderDto.setPaymentMethod(PaymentMethod.CASH_BY_DELIVERY);
        orderDto.setTotalAmount(BigDecimal.valueOf(150));
        orderDto.setOrderItems(new LinkedHashSet<>());
        orderDto.getOrderItems().add(item);
    }

    @Test
    void getMyOrders_returnsPaginatedData() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenReturn(user);
        when(orderService.getAllOrdersByUserId(eq(user.getId()), anyInt(), anyInt()))
                .thenReturn(List.of(orderDto));
        when(orderService.getAllOrdersCountByUserId(user.getId())).thenReturn(1L);

        mockMvc.perform(get("/api/orders/my")
                        .with(user("user@example.com"))
                        .param("page", "1")
                        .param("pageSize", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.currentPage").value(1))
                .andExpect(jsonPath("$.pageSize").value(10))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getAllOrders_returnsPaginatedData() throws Exception {
        when(orderService.getAllOrders(1, 10)).thenReturn(List.of(orderDto));
        when(orderService.getAllOrdersRowsCount()).thenReturn(1L);

        mockMvc.perform(get("/api/orders")
                        .param("page", "1")
                        .param("pageSize", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.currentPage").value(1))
                .andExpect(jsonPath("$.pageSize").value(10))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void createOrder_returnsOrderDto() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenReturn(user);
        when(orderService.createOrder(user.getId(), PaymentMethod.CASH_BY_DELIVERY))
                .thenReturn(orderDto);

        mockMvc.perform(post("/api/orders")
                        .with(user("user@example.com"))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.orderStatus").value("PENDING"));
    }

    @Test
    void createOrderOnline_returnsCheckoutResponse() throws Exception {
        CheckoutResponse checkoutResponse = new CheckoutResponse();
        checkoutResponse.setCheckoutId("sess_123");

        when(userService.getUserByEmail("user@example.com")).thenReturn(user);
        when(orderService.validateOrderAndGetTotalPrice(user.getId())).thenReturn(BigDecimal.valueOf(150));
        when(stripeService.createCheckoutSession(anyString(), anyString(), anyLong(), any(CheckoutRequest.class)))
                .thenReturn(checkoutResponse);

        mockMvc.perform(post("/api/orders/online")
                        .with(user("user@example.com"))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.checkoutId").value("sess_123"));
    }

    @Test
    void deleteOrder_returnsSuccessMessage() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenReturn(user);

        mockMvc.perform(delete("/api/orders/1")
                        .with(user("user@example.com"))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Order  was successfully deleted"));
    }

    @Test
    void updateOrderStatus_returnsUpdatedOrder() throws Exception {
        when(orderService.updateOrderStatus(1L, OrderStatus.CONFIRMED)).thenReturn(orderDto);

        mockMvc.perform(patch("/api/orders/1")
                        .param("status", "CONFIRMED")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getOrderById_returnsOrder() throws Exception {
        when(orderService.getOrderById(1L)).thenReturn(orderDto);

        mockMvc.perform(get("/api/orders/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }
}
