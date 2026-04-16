package com.appliances.cart.service;

import com.appliances.appliance.model.Appliance;
import com.appliances.appliance.repository.ApplianceRepository;
import com.appliances.cart.dto.CartDto;
import com.appliances.cart.model.Cart;
import com.appliances.cart.model.CartRow;
import com.appliances.cart.repository.CartRepository;
import com.appliances.exception.not_found.ApplianceNotFoundException;
import com.appliances.exception.not_found.UserNotFoundException;
import com.appliances.exception.validation.CartValidationException;
import com.appliances.exception.validation.ValidationException;
import com.appliances.user.model.User;
import com.appliances.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ApplianceRepository applianceRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public CartDto addProductToCart(Long userId, Long applianceId) {
        User user = getUser(userId);

        Appliance appliance = applianceRepository.findById(applianceId)
                .orElseThrow(() -> new ApplianceNotFoundException("Appliance not found"));
        Integer quantityAvailable = appliance.getQuantityAvailable();
        if (quantityAvailable == 0) {
            throw new CartValidationException("Product out of stock");
        }

        Cart cart = getOrCreateCart(user);

        Optional<CartRow> existingRow = getCartRows(cart).stream()
                .filter(r -> r.getAppliance().getId().equals(applianceId))
                .findFirst();

        if (existingRow.isPresent()) {
            CartRow row = existingRow.get();
            if (row.getQuantity() >= quantityAvailable) {
                row.setQuantity(quantityAvailable);
            }
            else {
                row.setQuantity(row.getQuantity() + 1);
            }
        } else {
            CartRow row = new CartRow();
            row.setAppliance(appliance);
            row.setQuantity(1);
            row.setCart(cart);
            cart.getCartRowSet().add(row);
        }

        Cart saved = cartRepository.save(cart);
        return modelMapper.map(saved, CartDto.class);
    }

    @Override
    @Transactional
    public CartDto removeProductFromCart(Long userId, Long applianceId) {
        User user = getUser(userId);

        Cart cart = getOrCreateCart(user);

        getCartRows(cart).removeIf(row -> row.getAppliance().getId().equals(applianceId));

        Cart saved = cartRepository.save(cart);
        return modelMapper.map(saved, CartDto.class);
    }

    @Override
    @Transactional
    public CartDto updateProductQuantity(Long userId, Long applianceId, int newQuantity) {
        if (newQuantity < 1) throw new ValidationException("Quantity must be more than 1");
        User user = getUser(userId);

        Cart cart = getOrCreateCart(user);

        Optional<CartRow> rowOpt = getCartRows(cart).stream()
                .filter(row -> row.getAppliance().getId().equals(applianceId))
                .findFirst();

        if (rowOpt.isEmpty()) {
            throw new CartValidationException("Product not found in cart");
        }

        CartRow cartRow = rowOpt.get();
        Appliance appliance = cartRow.getAppliance();
        if (newQuantity > appliance.getQuantityAvailable()) {
            throw new CartValidationException(
                    "Only " + appliance.getQuantityAvailable() + " items left in stock"
            );
        }
        cartRow.setQuantity(newQuantity);

        Cart saved = cartRepository.save(cart);
        return modelMapper.map(saved, CartDto.class);
    }

    @Override
    @Transactional
    public CartDto getCart(Long userId) {
        User user = getUser(userId);

        Cart saved = getOrCreateCart(user);
        return modelMapper.map(saved, CartDto.class);
    }

    @Override
    public Cart getCartEntityByUserId(Long userId) {
        User user = getUser(userId);
        return getOrCreateCart(user);
    }

    @Override
    public void clearCart(Long userId) {
        User user = getUser(userId);
        Cart cart =  getOrCreateCart(user);
        cart.getCartRowSet().clear();
        cartRepository.save(cart);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(user);
                    return cartRepository.saveAndFlush(cart);
                });
    }

    private Set<CartRow> getCartRows(Cart cart) {
        if (cart.getCartRowSet() == null) {
            cart.setCartRowSet(new LinkedHashSet<>());
        }
        return cart.getCartRowSet();
    }

}
