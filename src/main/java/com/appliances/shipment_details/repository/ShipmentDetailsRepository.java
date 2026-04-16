package com.appliances.shipment_details.repository;

import com.appliances.shipment_details.model.ShipmentDetails;
import com.appliances.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShipmentDetailsRepository extends JpaRepository<ShipmentDetails, Long> {
    Optional<ShipmentDetails> findFirstByUserOrderByIdDesc(User user);
}
