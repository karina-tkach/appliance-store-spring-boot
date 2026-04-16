package com.appliances.config;

import com.appliances.cart.dto.CartDto;
import com.appliances.cart.dto.CartRowDto;
import com.appliances.cart.model.Cart;
import com.appliances.cart.model.CartRow;
import com.appliances.order.dto.OrderDto;
import com.appliances.order.dto.OrderItemDto;
import com.appliances.order.model.Order;
import com.appliances.order.model.OrderItem;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
public class MainConfig {
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();

        mapper.addMappings(new PropertyMap<CartRow, CartRowDto>() {
            @Override
            protected void configure() {
                map().setId(source.getId());
                map().setApplianceId(source.getAppliance().getId());
                map().setApplianceName(source.getAppliance().getName());
                map().setApplianceImage(source.getAppliance().getImageUrl());
                map().setPrice(source.getAppliance().getPrice());
                map().setQuantity(source.getQuantity());
                map().setQuantityAvailable(source.getAppliance().getQuantityAvailable());
                map().setTotalAmount(source.getTotalAmount());
            }
        });

        Converter<Cart, Set<CartRowDto>> cartRowsConverter = ctx -> {
            Cart cart = ctx.getSource();

            if (cart.getCartRowSet() == null) {
                return new LinkedHashSet<>();
            }

            return cart.getCartRowSet().stream()
                    .map(row -> mapper.map(row, CartRowDto.class))
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        };

        Converter<Cart, BigDecimal> totalAmountConverter = ctx -> {
            Cart cart = ctx.getSource();

            if (cart.getCartRowSet() == null) {
                return BigDecimal.ZERO;
            }

            return cart.getCartRowSet().stream()
                    .map(CartRow::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        };

        mapper.typeMap(Cart.class, CartDto.class)
                .addMappings(m -> {
                    m.map(Cart::getId, CartDto::setId);

                    m.using(cartRowsConverter)
                            .map(src -> src, CartDto::setCartRowSet);

                    m.using(totalAmountConverter)
                            .map(src -> src, CartDto::setTotalCartAmount);
                });

        mapper.addMappings(new PropertyMap<OrderItem, OrderItemDto>() {
            @Override
            protected void configure() {
                map().setId(source.getId());
                map().setApplianceId(source.getAppliance().getId());
                map().setApplianceName(source.getAppliance().getName());
                map().setApplianceImage(source.getAppliance().getImageUrl());
                map().setPrice(source.getAppliance().getPrice());
                map().setQuantity(source.getQuantity());
                map().setTotalAmount(source.getTotalAmount());
            }
        });

        Converter<Order, Set<OrderItemDto>> orderItemsConverter = ctx -> {
            Order order = ctx.getSource();

            return order.getOrderItems().stream()
                    .map(row -> mapper.map(row, OrderItemDto.class))
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        };

        mapper.typeMap(Order.class, OrderDto.class)
                .addMappings(m -> {
                    m.map(Order::getId, OrderDto::setId);
                    m.map(Order::getOrderDate, OrderDto::setOrderDate);
                    m.map(Order::getTotalAmount, OrderDto::setTotalAmount);
                    m.map(Order::getOrderStatus, OrderDto::setOrderStatus);
                    m.map(Order::getTotalAmount, OrderDto::setTotalAmount);
                    m.map(Order::getPaymentMethod, OrderDto::setPaymentMethod);
                    m.map(src -> src.getUser().getEmail(), OrderDto::setEmail);

                    m.using(orderItemsConverter)
                            .map(src -> src, OrderDto::setOrderItems);
                });


        return mapper;
    }
}
