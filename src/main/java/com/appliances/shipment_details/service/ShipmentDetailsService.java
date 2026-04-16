package com.appliances.shipment_details.service;

import com.appliances.shipment_details.dto.ShipmentDetailsDto;
import com.appliances.shipment_details.model.ShipmentDetails;

public interface ShipmentDetailsService {
    ShipmentDetailsDto getLastShipmentDetails(Long userId);
    ShipmentDetailsDto addShipmentDetails(Long userId,  ShipmentDetailsDto shipmentDetailsDto);
    ShipmentDetails getLastShipmentDetailsEntityByUserId(Long userId);
}
