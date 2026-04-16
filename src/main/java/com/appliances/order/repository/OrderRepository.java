package com.appliances.order.repository;

import com.appliances.order.model.Order;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Slice<Object> findAllByUser_Id(Long userId, Pageable pageable);
    long countByUser_Id(Long userId);
}
