package com.appliances.cart.service;

import com.appliances.cart.dto.CartDto;
import com.appliances.cart.model.Cart;

public interface CartService {
    CartDto addProductToCart(Long userId, Long applianceId);
    CartDto removeProductFromCart(Long userId, Long applianceId);
    CartDto updateProductQuantity(Long userId, Long applianceId, int newQuantity);
    CartDto getCart(Long userId);
    Cart getCartEntityByUserId(Long userId);
    void clearCart(Long userId);
}
