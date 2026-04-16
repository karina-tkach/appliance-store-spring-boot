package com.appliances.shipment_details.controller;

import com.appliances.shipment_details.dto.ShipmentDetailsDto;
import com.appliances.shipment_details.service.ShipmentDetailsService;
import com.appliances.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/shipment-details")
@RequiredArgsConstructor
public class ShipmentDetailsController {
    private final ShipmentDetailsService shipmentDetailsService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<ShipmentDetailsDto> getShipmentDetails(Principal user) {
        return ResponseEntity.ok(shipmentDetailsService.getLastShipmentDetails(getUserId(user)));
    }

    @PostMapping
    public ResponseEntity<ShipmentDetailsDto> addShipmentDetails(Principal user, @Valid @RequestBody ShipmentDetailsDto shipmentDetails) {
        return ResponseEntity.ok(shipmentDetailsService.addShipmentDetails(getUserId(user), shipmentDetails));
    }

    private Long getUserId(Principal principal) {
        return userService.getUserByEmail(principal.getName()).getId();
    }
}
