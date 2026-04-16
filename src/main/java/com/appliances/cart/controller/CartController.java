package com.appliances.cart.controller;

import com.appliances.cart.dto.CartDto;
import com.appliances.cart.service.CartService;
import com.appliances.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<CartDto> getCart(Principal user) {
        return ResponseEntity.ok(cartService.getCart(getUserId(user)));
    }

    @PostMapping("/items/{applianceId}")
    public ResponseEntity<CartDto> addToCart(@PathVariable Long applianceId, Principal user) {
        return ResponseEntity.ok(cartService.addProductToCart(getUserId(user), applianceId));
    }

    @DeleteMapping("/items/{applianceId}")
    public ResponseEntity<CartDto> removeFromCart(@PathVariable Long applianceId, Principal user) {
        return ResponseEntity.ok(cartService.removeProductFromCart(getUserId(user), applianceId));
    }

    @PatchMapping("/items/{applianceId}")
    public ResponseEntity<CartDto> updateCart(@PathVariable Long applianceId,  @RequestParam(defaultValue = "1") int quantity, Principal user) {
        return ResponseEntity.ok(cartService.updateProductQuantity(getUserId(user), applianceId, quantity));
    }

    private Long getUserId(Principal principal) {
        return userService.getUserByEmail(principal.getName()).getId();
    }
}
