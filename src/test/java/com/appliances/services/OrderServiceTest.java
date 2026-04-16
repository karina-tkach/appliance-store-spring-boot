package com.appliances.services;

import com.appliances.appliance.model.Appliance;
import com.appliances.appliance.repository.ApplianceRepository;
import com.appliances.cart.model.Cart;
import com.appliances.cart.model.CartRow;
import com.appliances.cart.service.CartService;
import com.appliances.config.MainConfig;
import com.appliances.exception.not_found.OrderNotFoundException;
import com.appliances.exception.validation.OrderValidationException;
import com.appliances.mail.MailSenderService;
import com.appliances.order.dto.OrderDto;
import com.appliances.order.model.Order;
import com.appliances.order.model.OrderStatus;
import com.appliances.order.model.PaymentMethod;
import com.appliances.order.repository.OrderRepository;
import com.appliances.order.service.OrderServiceImpl;
import com.appliances.shipment_details.model.ShipmentDetails;
import com.appliances.shipment_details.service.ShipmentDetailsService;
import com.appliances.user.model.Role;
import com.appliances.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.mail.MessagingException;
import org.springframework.test.context.ContextConfiguration;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@ContextConfiguration(classes = MainConfig.class)
class OrderServiceTest
{
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CartService cartService;
    @Mock
    private ShipmentDetailsService shipmentDetailsService;
    @Mock
    private ApplianceRepository applianceRepository;
    @Mock
    private MailSenderService mailSenderService;

    private ModelMapper modelMapper;
    private OrderServiceImpl orderService;

    private Cart cart;
    private Appliance appliance;
    private ShipmentDetails shipmentDetails;
    private User user;

    @BeforeEach
    void setup() {
        modelMapper = new MainConfig().modelMapper();
        orderService = new OrderServiceImpl(
                orderRepository,
                cartService,
                shipmentDetailsService,
                applianceRepository,
                modelMapper,
                mailSenderService
        );

        appliance = new Appliance();
        appliance.setId(10L);
        appliance.setName("Smart Fridge");
        appliance.setQuantityAvailable(5);
        appliance.setPrice(BigDecimal.valueOf(100));

        CartRow row = new CartRow();
        row.setId(1L);
        row.setAppliance(appliance);
        row.setQuantity(2);

        user = new User(1L, "John", "john@example.com", "p", Role.ROLE_CLIENT);

        cart = new Cart();
        cart.setId(1L);
        cart.setCartRowSet(new LinkedHashSet<>());
        cart.getCartRowSet().add(row);
        cart.setUser(user);

        row.setCart(cart);

        shipmentDetails = new ShipmentDetails();
        shipmentDetails.setFirstName("John");
        shipmentDetails.setLastName("Doe");
    }

    @Test
    void createOrder_success_cashByDelivery() throws MessagingException, UnsupportedEncodingException {
        when(cartService.getCartEntityByUserId(1L)).thenReturn(cart);
        when(shipmentDetailsService.getLastShipmentDetailsEntityByUserId(1L)).thenReturn(shipmentDetails);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        OrderDto dto = orderService.createOrder(1L, PaymentMethod.CASH_BY_DELIVERY);

        assertNotNull(dto);
        assertEquals(OrderStatus.PENDING, dto.getOrderStatus());
        assertEquals(BigDecimal.valueOf(200), dto.getTotalAmount());
        verify(applianceRepository, times(1)).save(any(Appliance.class));
        verify(mailSenderService, times(1)).sendEmail(anyString(), anyString(), anyString());
    }

    @Test
    void createOrder_emptyCart_throwsException() {
        cart.setCartRowSet(new LinkedHashSet<>());
        when(cartService.getCartEntityByUserId(1L)).thenReturn(cart);

        OrderValidationException ex = assertThrows(OrderValidationException.class,
                () -> orderService.createOrder(1L, PaymentMethod.CASH_BY_DELIVERY));

        assertEquals("Cart is empty, cannot create order", ex.getMessage());
    }

    @Test
    void validateOrderAndGetTotalPrice_success() {
        when(cartService.getCartEntityByUserId(1L)).thenReturn(cart);
        when(shipmentDetailsService.getLastShipmentDetailsEntityByUserId(1L)).thenReturn(shipmentDetails);

        BigDecimal total = orderService.validateOrderAndGetTotalPrice(1L);
        assertEquals(BigDecimal.valueOf(200), total);
    }

    @Test
    void validateOrderAndGetTotalPrice_notEnoughStock_throwsException() {
        appliance.setQuantityAvailable(1);
        when(cartService.getCartEntityByUserId(1L)).thenReturn(cart);

        OrderValidationException ex = assertThrows(OrderValidationException.class,
                () -> orderService.validateOrderAndGetTotalPrice(1L));

        assertTrue(ex.getMessage().contains("Not enough stock for appliance"));
    }

    @Test
    void deleteOrder_success() {
        Order order = new Order();
        order.setId(1L);
        order.setUser(user);
        order.setOrderStatus(OrderStatus.PENDING);
        order.setOrderItems(new LinkedHashSet<>());

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.deleteOrder(1L, 1L);

        verify(orderRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteOrder_notPending_throwsException() {
        Order order = new Order();
        order.setId(1L);
        order.setUser(user);
        order.setOrderStatus(OrderStatus.PAID);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderValidationException ex = assertThrows(OrderValidationException.class,
                () -> orderService.deleteOrder(1L, 1L));

        assertEquals("Order is not pending, cannot delete order", ex.getMessage());
    }

    @Test
    void updateOrderStatus_success_cancelled() throws MessagingException, UnsupportedEncodingException {
        Order order = new Order();
        order.setId(1L);
        order.setOrderStatus(OrderStatus.PENDING);
        order.setOrderItems(new LinkedHashSet<>());
        order.setUser(new User(1L, "user", "user@gmail.com", "Password1", Role.ROLE_CLIENT));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        OrderDto dto = orderService.updateOrderStatus(1L, OrderStatus.CANCELLED);

        assertEquals(OrderStatus.CANCELLED, dto.getOrderStatus());
        verify(mailSenderService, times(1)).sendEmail(anyString(), anyString(), anyString());
    }

    @Test
    void updateOrderStatus_invalidTransition_throwsException() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderStatus(OrderStatus.DELIVERED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderValidationException ex = assertThrows(OrderValidationException.class,
                () -> orderService.updateOrderStatus(1L, OrderStatus.PENDING));

        assertTrue(ex.getMessage().contains("Cannot change order status"));
    }

    @Test
    void getOrderById_success() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderDate(LocalDate.now());
        order.setOrderStatus(OrderStatus.PENDING);
        order.setOrderItems(new LinkedHashSet<>());
        order.setTotalAmount(BigDecimal.valueOf(200));
        order.setUser(user);
        order.setShipmentDetails(shipmentDetails);
        order.setPaymentMethod(PaymentMethod.CASH_BY_DELIVERY);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderDto dto = orderService.getOrderById(1L);
        assertNotNull(dto);
        assertEquals(1L, dto.getId());
    }

    @Test
    void getOrderById_notFound_throwsException() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        OrderNotFoundException ex = assertThrows(OrderNotFoundException.class,
                () -> orderService.getOrderById(1L));

        assertEquals("Order not found", ex.getMessage());
    }

    @Test
    void getAllOrders_returnsPagedOrders() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderDate(LocalDate.now());
        order.setOrderStatus(OrderStatus.PENDING);
        order.setOrderItems(new LinkedHashSet<>());
        order.setTotalAmount(BigDecimal.valueOf(200));
        order.setUser(user);
        order.setShipmentDetails(shipmentDetails);
        order.setPaymentMethod(PaymentMethod.CASH_BY_DELIVERY);

        Order order2 = new Order();
        order2.setId(2L);
        order2.setOrderDate(LocalDate.now());
        order2.setOrderStatus(OrderStatus.PENDING);
        order2.setOrderItems(new LinkedHashSet<>());
        order2.setTotalAmount(BigDecimal.valueOf(200));
        order2.setUser(user);
        order2.setShipmentDetails(shipmentDetails);
        order2.setPaymentMethod(PaymentMethod.CASH_BY_DELIVERY);

        var pageMock = mock(org.springframework.data.domain.Page.class);
        when(pageMock.getContent()).thenReturn(List.of(order, order2));
        when(orderRepository.findAll(any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(pageMock);

        var orders = orderService.getAllOrders(1, 10);

        assertEquals(2, orders.size());
        assertEquals(1L, orders.get(0).getId());
        assertEquals(2L, orders.get(1).getId());
    }

    @Test
    void getAllOrdersRowsCount_returnsTotalCount() {
        when(orderRepository.count()).thenReturn(5L);

        long count = orderService.getAllOrdersRowsCount();
        assertEquals(5L, count);
    }

    @Test
    void getAllOrdersByUserId_returnsPagedOrdersForUser() {
        Long userId = 1L;

        Order order = new Order();
        order.setId(1L);
        order.setOrderDate(LocalDate.now());
        order.setOrderStatus(OrderStatus.PENDING);
        order.setOrderItems(new LinkedHashSet<>());
        order.setTotalAmount(BigDecimal.valueOf(200));
        order.setUser(user);
        order.setShipmentDetails(shipmentDetails);
        order.setPaymentMethod(PaymentMethod.CASH_BY_DELIVERY);

        Order order2 = new Order();
        order2.setId(2L);
        order2.setOrderDate(LocalDate.now());
        order2.setOrderStatus(OrderStatus.PENDING);
        order2.setOrderItems(new LinkedHashSet<>());
        order2.setTotalAmount(BigDecimal.valueOf(200));
        order2.setUser(user);
        order2.setShipmentDetails(shipmentDetails);
        order2.setPaymentMethod(PaymentMethod.CASH_BY_DELIVERY);

        var pageMock = mock(org.springframework.data.domain.Page.class);
        when(pageMock.getContent()).thenReturn(List.of(order, order2));
        when(orderRepository.findAllByUser_Id(eq(userId), any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(pageMock);

        var orders = orderService.getAllOrdersByUserId(userId, 1, 10);

        assertEquals(2, orders.size());
        assertEquals(1L, orders.get(0).getId());
        assertEquals(2L, orders.get(1).getId());
    }

    @Test
    void getAllOrdersCountByUserId_returnsCorrectCount() {
        Long userId = 1L;
        when(orderRepository.countByUser_Id(userId)).thenReturn(3L);

        long count = orderService.getAllOrdersCountByUserId(userId);
        assertEquals(3L, count);
    }

}
