package com.appliances.order.controller;

import com.appliances.order.dto.OrderDto;
import com.appliances.order.model.OrderStatus;
import com.appliances.order.model.PaymentMethod;
import com.appliances.order.service.OrderService;
import com.appliances.stripe.dto.CheckoutRequest;
import com.appliances.stripe.dto.CheckoutResponse;
import com.appliances.stripe.service.StripeService;
import com.appliances.user.model.User;
import com.appliances.user.service.UserService;
import com.stripe.exception.StripeException;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    private final UserService userService;
    private final StripeService stripeService;

    @Value("${app.cors.front-end-url}")
    private String frontendHost;

    @GetMapping("/my")
    public ResponseEntity<Map<String, Object>> getMyOrders(Principal user, @RequestParam(defaultValue = "1") int page,
                                                           @RequestParam(defaultValue = "10") int pageSize) {
        List<OrderDto> orderDtos = orderService
                .getAllOrdersByUserId(getUserId(user), page, pageSize);
        long rows = orderService.getAllOrdersCountByUserId(getUserId(user));

        Map<String, Object> response = new HashMap<>();
        response.put("data", orderDtos);
        response.put("currentPage", page);
        response.put("pageSize", pageSize);
        response.put("totalPages", (long) Math.ceil(rows / (float) pageSize));

        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<Map<String, Object>> getAllOrders(@RequestParam(defaultValue = "1") int page,
                                                           @RequestParam(defaultValue = "10") int pageSize) {
        List<OrderDto> orderDtos = orderService
                .getAllOrders(page, pageSize);
        long rows = orderService.getAllOrdersRowsCount();

        Map<String, Object> response = new HashMap<>();
        response.put("data", orderDtos);
        response.put("currentPage", page);
        response.put("pageSize", pageSize);
        response.put("totalPages", (long) Math.ceil(rows / (float) pageSize));

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<OrderDto> createOrder(Principal user) throws MessagingException, UnsupportedEncodingException {
        return ResponseEntity.ok(orderService.createOrder(getUserId(user), PaymentMethod.CASH_BY_DELIVERY));
    }

    @PostMapping("/online")
    public ResponseEntity<?> createOrderOnline(Principal user) throws StripeException {
        User buyer = userService.getUserByEmail(user.getName());

        BigDecimal totalAmount = orderService.validateOrderAndGetTotalPrice(buyer.getId());

        CheckoutRequest checkoutRequest = new CheckoutRequest();
        checkoutRequest.setAmount(totalAmount);
        checkoutRequest.setSuccessUrl(frontendHost + "/success");
        checkoutRequest.setCancelUrl(frontendHost + "/cancel");

        CheckoutResponse checkoutResponse = stripeService.createCheckoutSession(buyer.getName(),
                buyer.getEmail(), buyer.getId(), checkoutRequest);

        return ResponseEntity.ok(checkoutResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrder(@PathVariable Long id, Principal user) {
        orderService.deleteOrder(getUserId(user), id);
        return ResponseEntity.ok(Map.of("message", "Order  was successfully deleted"));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<OrderDto> updateOrderStatus(@PathVariable Long id, @RequestParam(defaultValue = "PENDING") OrderStatus status) throws MessagingException, UnsupportedEncodingException {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, status));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    private Long getUserId(Principal principal) {
        return userService.getUserByEmail(principal.getName()).getId();
    }
}
