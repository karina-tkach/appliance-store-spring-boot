package com.appliances.controllers;

import com.appliances.cart.controller.CartController;
import com.appliances.cart.dto.CartDto;
import com.appliances.cart.dto.CartRowDto;
import com.appliances.cart.service.CartService;
import com.appliances.exception.not_found.ApplianceNotFoundException;
import com.appliances.exception.not_found.UserNotFoundException;
import com.appliances.exception.validation.CartValidationException;
import com.appliances.user.model.Role;
import com.appliances.user.model.User;
import com.appliances.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.LinkedHashSet;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
class CartControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CartService cartService;

    @MockBean
    private UserService userService;

    private User user;
    private CartDto cartDto;

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(1L);
        user.setEmail("user@example.com");
        user.setRole(Role.ROLE_ADMIN);


        CartRowDto row = new CartRowDto();
        row.setId(1L);
        row.setApplianceId(10L);
        row.setApplianceImage("img.img");
        row.setQuantity(2);
        row.setQuantityAvailable(10);
        row.setPrice(BigDecimal.valueOf(150));
        row.setTotalAmount(BigDecimal.valueOf(300));

        cartDto = new CartDto();
        cartDto.setId(1L);
        cartDto.setCartRowSet(new LinkedHashSet<>());
        cartDto.getCartRowSet().add(row);
        cartDto.setTotalCartAmount(BigDecimal.valueOf(300));
    }

    @Test
    void getCart_returnsCartDto() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenReturn(user);
        when(cartService.getCart(user.getId())).thenReturn(cartDto);

        mockMvc.perform(get("/api/cart")
                        .with(user("user@example.com"))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.cartRowSet[0].applianceId").value(10))
                .andExpect(jsonPath("$.cartRowSet[0].quantity").value(2))
                .andExpect(jsonPath("$.totalCartAmount").value(300));
    }

    @Test
    void getCart_userNotFound_returnsNotFound() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(get("/api/cart").with(user("user@example.com")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }


    @Test
    void addToCart_success_returnsUpdatedCart() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenReturn(user);
        when(cartService.addProductToCart(user.getId(), 10L)).thenReturn(cartDto);

        mockMvc.perform(post("/api/cart/items/10")
                        .with(user("user@example.com"))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartRowSet[0].applianceId").value(10));
    }

    @Test
    void addToCart_applianceNotFound_returnsNotFound() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenReturn(user);
        when(cartService.addProductToCart(user.getId(), 99L))
                .thenThrow(new ApplianceNotFoundException("Appliance not found"));

        mockMvc.perform(post("/api/cart/items/99")
                        .with(user("user@example.com"))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Appliance not found"));
    }

    @Test
    void addToCart_quantityExceedsStock_returnsBadRequest() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenReturn(user);
        when(cartService.addProductToCart(user.getId(), 10L))
                .thenThrow(new CartValidationException("Quantity exceeds available stock"));

        mockMvc.perform(post("/api/cart/items/10").with(user("user@example.com")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Quantity exceeds available stock"));
    }

    @Test
    void removeFromCart_success_returnsUpdatedCart() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenReturn(user);
        when(cartService.removeProductFromCart(user.getId(), 10L)).thenReturn(cartDto);

        mockMvc.perform(delete("/api/cart/items/10")
                        .with(user("user@example.com"))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartRowSet[0].applianceId").value(10));
    }

    @Test
    void removeFromCart_notInCart_returnsNotFound() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenReturn(user);
        when(cartService.removeProductFromCart(user.getId(), 99L))
                .thenThrow(new ApplianceNotFoundException("Product not found in cart"));

        mockMvc.perform(delete("/api/cart/items/99").with(user("user@example.com")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product not found in cart"));
    }

    @Test
    void updateCart_success_returnsUpdatedCart() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenReturn(user);
        when(cartService.updateProductQuantity(user.getId(), 10L, 5)).thenReturn(cartDto);

        mockMvc.perform(patch("/api/cart/items/10")
                        .param("quantity", "5")
                        .with(user("user@example.com"))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartRowSet[0].applianceId").value(10))
                .andExpect(jsonPath("$.cartRowSet[0].quantity").value(2)); // original row quantity
    }

    @Test
    void updateCart_quantityExceedsStock_returnsBadRequest() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenReturn(user);
        when(cartService.updateProductQuantity(user.getId(), 10L, 100))
                .thenThrow(new CartValidationException("Quantity exceeds available stock"));

        mockMvc.perform(patch("/api/cart/items/10")
                        .param("quantity", "100")
                        .with(user("user@example.com")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Quantity exceeds available stock"));
    }

    @Test
    void updateCart_quantityZero_removesItem_returnsCart() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenReturn(user);

        CartDto emptyCart = new CartDto();
        emptyCart.setId(1L);
        emptyCart.setCartRowSet(new LinkedHashSet<>());
        emptyCart.setTotalCartAmount(BigDecimal.ZERO);

        when(cartService.updateProductQuantity(user.getId(), 10L, 0)).thenReturn(emptyCart);

        mockMvc.perform(patch("/api/cart/items/10")
                        .param("quantity", "0")
                        .with(user("user@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartRowSet.length()").value(0))
                .andExpect(jsonPath("$.totalCartAmount").value(0));
    }
}
