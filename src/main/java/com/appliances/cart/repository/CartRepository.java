package com.appliances.cart.repository;

import com.appliances.cart.model.Cart;
import com.appliances.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUser(User user);
}
