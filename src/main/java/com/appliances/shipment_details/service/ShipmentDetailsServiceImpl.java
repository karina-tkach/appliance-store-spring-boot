package com.appliances.shipment_details.service;

import com.appliances.exception.not_found.ShipmentDetailsNotFoundException;
import com.appliances.exception.not_found.UserNotFoundException;
import com.appliances.shipment_details.dto.ShipmentDetailsDto;
import com.appliances.shipment_details.model.ShipmentDetails;
import com.appliances.shipment_details.repository.ShipmentDetailsRepository;
import com.appliances.user.model.User;
import com.appliances.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ShipmentDetailsServiceImpl implements ShipmentDetailsService {
    private final ShipmentDetailsRepository shipmentDetailsRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;


    @Override
    public ShipmentDetailsDto getLastShipmentDetails(Long userId) {
        User user = getUser(userId);
        ShipmentDetails last = shipmentDetailsRepository
                .findFirstByUserOrderByIdDesc(user)
                .orElseThrow(() -> new ShipmentDetailsNotFoundException("Shipment details for user are not found"));

        return modelMapper.map(last, ShipmentDetailsDto.class);
    }

    @Override
    public ShipmentDetailsDto addShipmentDetails(Long userId, ShipmentDetailsDto shipmentDetailsDto) {
        User user = getUser(userId);
        shipmentDetailsDto.setId(null);
        ShipmentDetails newDetails = modelMapper.map(shipmentDetailsDto, ShipmentDetails.class);
        newDetails.setUser(user);
        ShipmentDetails saved = shipmentDetailsRepository.save(newDetails);
        return modelMapper.map(saved, ShipmentDetailsDto.class);
    }


    @Override
    public ShipmentDetails getLastShipmentDetailsEntityByUserId(Long userId) {
        User user = getUser(userId);
        return shipmentDetailsRepository.findFirstByUserOrderByIdDesc(user)
                .orElseThrow(() -> new ShipmentDetailsNotFoundException("Shipment details for user are not found"));
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}
