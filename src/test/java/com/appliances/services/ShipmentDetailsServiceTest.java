package com.appliances.services;

import com.appliances.exception.not_found.ShipmentDetailsNotFoundException;
import com.appliances.exception.not_found.UserNotFoundException;
import com.appliances.shipment_details.dto.ShipmentDetailsDto;
import com.appliances.shipment_details.model.ShipmentDetails;
import com.appliances.shipment_details.repository.ShipmentDetailsRepository;
import com.appliances.shipment_details.service.ShipmentDetailsServiceImpl;
import com.appliances.user.model.User;
import com.appliances.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Spy;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShipmentDetailsServiceTest {
    @Mock
    private ShipmentDetailsRepository shipmentDetailsRepository;

    @Mock
    private UserRepository userRepository;

    @Spy
    private ModelMapper modelMapper = new ModelMapper();

    @InjectMocks
    private ShipmentDetailsServiceImpl service;

    private User user;
    private ShipmentDetails lastDetails;

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(1L);
        user.setName("User");
        user.setEmail("user@example.com");
        user.setPassword("password");

        lastDetails = new ShipmentDetails();
        lastDetails.setId(100L);
        lastDetails.setUser(user);
        lastDetails.setFirstName("User");
        lastDetails.setLastName("Last");
        lastDetails.setPhoneNumber("123456789");
        lastDetails.setAddress("123 Main St");
        lastDetails.setCity("Cityville");
        lastDetails.setPostalCode("12345");
    }

    @Test
    void getLastShipmentDetails_success_returnsDto() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(shipmentDetailsRepository.findFirstByUserOrderByIdDesc(user)).thenReturn(Optional.of(lastDetails));

        ShipmentDetailsDto result = service.getLastShipmentDetails(1L);

        assertNotNull(result);
        assertEquals(lastDetails.getId(), result.getId());
        assertEquals("123 Main St", result.getAddress());
    }

    @Test
    void getLastShipmentDetails_noUser_throwsUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.getLastShipmentDetails(1L));
    }

    @Test
    void getLastShipmentDetails_noDetails_throwsShipmentDetailsNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(shipmentDetailsRepository.findFirstByUserOrderByIdDesc(user)).thenReturn(Optional.empty());

        assertThrows(ShipmentDetailsNotFoundException.class, () -> service.getLastShipmentDetails(1L));
    }

    @Test
    void addShipmentDetails_success_savesAndReturnsDto() {
        ShipmentDetailsDto newDto = new ShipmentDetailsDto();
        newDto.setAddress("456 New St");
        newDto.setCity("New City");
        newDto.setPostalCode("67890");

        ShipmentDetails toSave = modelMapper.map(newDto, ShipmentDetails.class);
        toSave.setUser(user);

        ShipmentDetails saved = new ShipmentDetails();
        saved.setId(101L);
        saved.setUser(user);
        saved.setAddress("456 New St");
        saved.setCity("New City");
        saved.setPostalCode("67890");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(shipmentDetailsRepository.save(any(ShipmentDetails.class))).thenReturn(saved);

        ShipmentDetailsDto result = service.addShipmentDetails(1L, newDto);

        assertNotNull(result);
        assertEquals(101L, result.getId());
        assertEquals("456 New St", result.getAddress());

        verify(shipmentDetailsRepository).save(any(ShipmentDetails.class));
    }
}
