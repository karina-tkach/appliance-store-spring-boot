package com.appliances.order.service;

import com.appliances.appliance.model.Appliance;
import com.appliances.appliance.repository.ApplianceRepository;
import com.appliances.cart.model.Cart;
import com.appliances.cart.model.CartRow;
import com.appliances.cart.service.CartService;
import com.appliances.exception.not_found.OrderNotFoundException;
import com.appliances.exception.validation.OrderValidationException;
import com.appliances.mail.MailSenderService;
import com.appliances.order.dto.OrderDto;
import com.appliances.order.model.Order;
import com.appliances.order.model.OrderItem;
import com.appliances.order.model.OrderStatus;
import com.appliances.order.model.PaymentMethod;
import com.appliances.order.repository.OrderRepository;
import com.appliances.shipment_details.model.ShipmentDetails;
import com.appliances.shipment_details.service.ShipmentDetailsService;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements  OrderService {
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ShipmentDetailsService shipmentDetailsService;
    private final ApplianceRepository applianceRepository;
    private final ModelMapper modelMapper;
    private final MailSenderService mailSenderService;

    @Value("${app.cors.front-end-url}")
    private String frontendBaseUrl;

    @Override
    @Transactional
    public OrderDto createOrder(Long userId, PaymentMethod paymentMethod) throws MessagingException, UnsupportedEncodingException {
        Cart cart = cartService.getCartEntityByUserId(userId);
        validateOrder(cart);

        ShipmentDetails shipmentDetails = shipmentDetailsService.getLastShipmentDetailsEntityByUserId(userId);

        Order order = new Order();
        order.setUser(cart.getUser());

        if (paymentMethod.equals(PaymentMethod.CASH_BY_DELIVERY)) {
            order.setOrderStatus(OrderStatus.PENDING);
        }
        else {
            order.setOrderStatus(OrderStatus.PAID);
        }
        order.setOrderDate(LocalDate.now());
        order.setPaymentMethod(paymentMethod);
        order.setShipmentDetails(shipmentDetails);
        order.setOrderItems(cart.getCartRowSet().stream().map(cartItem -> {
            Appliance appliance = cartItem.getAppliance();
            appliance.setQuantityAvailable(appliance.getQuantityAvailable() - cartItem.getQuantity());
            applianceRepository.save(appliance);
            return new OrderItem(
                    null,
                    appliance,
                    cartItem.getQuantity(),
                    order);
        }).collect(Collectors.toCollection(LinkedHashSet::new)));


        order.setTotalAmount(order.getOrderItems().stream()
                .map(OrderItem::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        Order savedOrder = orderRepository.save(order);
        cartService.clearCart(userId);

        String emailContent = createEmailContent(savedOrder);
        mailSenderService.sendEmail(cart.getUser().getEmail(), "Order Ticket - Appliance Shop", emailContent);

        return modelMapper.map(savedOrder, OrderDto.class);
    }

    @Override
    public BigDecimal validateOrderAndGetTotalPrice(Long userId) {
        Cart cart = cartService.getCartEntityByUserId(userId);
        if (cart.getCartRowSet() == null || cart.getCartRowSet().isEmpty()) {
            throw new OrderValidationException("Cart is empty, cannot create order");
        }

        shipmentDetailsService.getLastShipmentDetailsEntityByUserId(userId);

        for (CartRow row : cart.getCartRowSet()) {
            Appliance appliance = row.getAppliance();

            if (row.getQuantity() > appliance.getQuantityAvailable()) {
                throw new OrderValidationException(
                        "Not enough stock for appliance: " + appliance.getName()
                                + ". Requested: " + row.getQuantity()
                                + ", Available: " + appliance.getQuantityAvailable()
                );
            }
        }

        return cart.getCartRowSet().stream()
                .map(CartRow::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validateOrder(Cart cart) {
        if (cart.getCartRowSet() == null || cart.getCartRowSet().isEmpty()) {
            throw new OrderValidationException("Cart is empty, cannot create order");
        }

        for (CartRow row : cart.getCartRowSet()) {
            Appliance appliance = row.getAppliance();

            if (row.getQuantity() > appliance.getQuantityAvailable()) {
                throw new OrderValidationException(
                        "Not enough stock for appliance: " + appliance.getName()
                                + ". Requested: " + row.getQuantity()
                                + ", Available: " + appliance.getQuantityAvailable()
                );
            }
        }
    }

    @Override
    @Transactional
    public void deleteOrder(Long userId, Long orderId) {
        Order saved = orderRepository.findById(orderId).orElseThrow(()-> new OrderNotFoundException("Order not found"));
        if (!userId.equals(saved.getUser().getId())) {
            throw new OrderNotFoundException("Order not found");
        }
        if (!saved.getOrderStatus().equals(OrderStatus.PENDING)){
            throw new OrderValidationException("Order is not pending, cannot delete order");
        }

        restoreStock(saved);

        orderRepository.deleteById(orderId);
    }

    @Override
    @Transactional
    public OrderDto updateOrderStatus(Long orderId, OrderStatus newStatus) throws MessagingException, UnsupportedEncodingException {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found"));

        OrderStatus currentStatus = order.getOrderStatus();

        if (!isValidTransition(currentStatus, newStatus)) {
            throw new OrderValidationException(
                    "Cannot change order status from " + currentStatus + " to " + newStatus
            );
        }

        if (newStatus == OrderStatus.CANCELLED) {
            restoreStock(order);
        }

        order.setOrderStatus(newStatus);
        orderRepository.save(order);

        mailSenderService.sendEmail(order.getUser().getEmail(), "Order Status - Appliance Shop"
                , "<h1>Your order status from " + order.getOrderDate() + " changed to: " + newStatus + "<h1/>");

        return modelMapper.map(order, OrderDto.class);
    }

    private boolean isValidTransition(OrderStatus current, OrderStatus next) {
        if (next == OrderStatus.CANCELLED) {
            return current == OrderStatus.PENDING
                    || current == OrderStatus.SHIPPED;
        }

        return switch (current) {
            case PENDING, PAID -> next == OrderStatus.CONFIRMED;
            case CONFIRMED -> next == OrderStatus.SHIPPED;
            case SHIPPED -> next == OrderStatus.DELIVERED;
            default -> false;
        };
    }

    private void restoreStock(Order order) {
        order.getOrderItems().forEach(item -> {
            Appliance appliance = item.getAppliance();
            appliance.setQuantityAvailable(
                    appliance.getQuantityAvailable() + item.getQuantity()
            );
            applianceRepository.save(appliance);
        });
    }


    @Override
    public List<OrderDto> getAllOrders(int pageNumber, int pageSize) {
        Pageable pageable = PageRequest.of(
                pageNumber-1,
                pageSize,
                Sort.by("id").descending()
        );

        return orderRepository.findAll(pageable).getContent()
                .stream()
                .map(m -> modelMapper.map(m, OrderDto.class))
                .toList();
    }

    @Override
    public long getAllOrdersRowsCount() {
        return orderRepository.count();
    }

    @Override
    public List<OrderDto> getAllOrdersByUserId(Long userId, int pageNumber, int pageSize) {
        Pageable pageable = PageRequest.of(
                pageNumber-1,
                pageSize,
                Sort.by("id").descending()
        );

        return orderRepository.findAllByUser_Id(userId, pageable).getContent()
                .stream()
                .map(m -> modelMapper.map(m, OrderDto.class))
                .toList();
    }

    @Override
    public long getAllOrdersCountByUserId(Long userId) {
        return orderRepository.countByUser_Id(userId);
    }

    @Override
    public OrderDto getOrderById(Long id) {
        Order saved = orderRepository.findById(id).orElseThrow(()-> new OrderNotFoundException("Order not found"));

        return modelMapper.map(saved, OrderDto.class);
    }

    private String createEmailContent(Order order) {
        String myOrdersUrl = frontendBaseUrl + "/my-orders";

        return "<h1 style=\"text-align: center; color: black; margin-top: 20px;\">Order Details</h1>" +
                "<table style=\"border-collapse: collapse; border: 2px solid black; margin: 0 auto; width: 400px;\">" +
                "<tr>" +
                "<th style=\"background-color: grey; padding: 10px; border-bottom: 1px solid black; border-right: 1px solid black; border-left: 1px solid black; width: 120px; text-align: left;\">Field</th>" +
                "<th style=\"padding: 10px; border-bottom: 1px solid black; border-right: 1px solid black; border-left: 1px solid black; width: 280px; text-align: left;\">Value</th>" +
                "</tr>" +
                "<tr>" +
                "<td style=\"padding: 10px; border-bottom: 1px solid black; border-right: 1px solid black; border-left: 1px solid black;\">Full Name</td>" +
                "<td style=\"padding: 10px; border-bottom: 1px solid black; border-right: 1px solid black;\">" + order.getShipmentDetails().getFirstName() + " " + order.getShipmentDetails().getLastName() + "</td>" +
                "</tr>" +
                "<tr>" +
                "<td style=\"padding: 10px; border-bottom: 1px solid black; border-right: 1px solid black; border-left: 1px solid black;\">Total Amount</td>" +
                "<td style=\"padding: 10px; border-bottom: 1px solid black; border-right: 1px solid black;\">" + order.getTotalAmount().toString() + "</td>" +
                "</tr>" +
                "<tr>" +
                "<td style=\"padding: 10px; border-bottom: 1px solid black; border-right: 1px solid black; border-left: 1px solid black;\">Order Status</td>" +
                "<td style=\"padding: 10px; border-bottom: 1px solid black; border-right: 1px solid black;\">" + order.getOrderStatus().toString() + "</td>" +
                "</tr>" +
                "<tr>" +
                "<td style=\"padding: 10px; border-bottom: 1px solid black; border-right: 1px solid black; border-left: 1px solid black;\">Payment Method</td>" +
                "<td style=\"padding: 10px; border-bottom: 1px solid black; border-right: 1px solid black;\">" + order.getPaymentMethod().toString() + "</td>" +
                "</tr>" +
                "</table>" +

                "<div style=\"text-align: center; margin-top: 30px;\">" +
                "<a href=\"" + myOrdersUrl + "\" " +
                "style=\"" +
                "display: inline-block;" +
                "padding: 12px 24px;" +
                "background-color: #2563eb;" +
                "color: white;" +
                "text-decoration: none;" +
                "border-radius: 8px;" +
                "font-weight: bold;" +
                "font-size: 16px;" +
                "\">" +
                "View My Orders" +
                "</a>" +
                "</div>";
    }
}
