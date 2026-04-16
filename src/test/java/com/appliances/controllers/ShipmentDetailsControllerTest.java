package com.appliances.controllers;
import com.appliances.exception.not_found.ShipmentDetailsNotFoundException;
import com.appliances.exception.not_found.UserNotFoundException;
import com.appliances.shipment_details.controller.ShipmentDetailsController;
import com.appliances.shipment_details.dto.ShipmentDetailsDto;
import com.appliances.shipment_details.service.ShipmentDetailsService;
import com.appliances.user.model.Role;
import com.appliances.user.model.User;
import com.appliances.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ShipmentDetailsController.class)
class ShipmentDetailsControllerTest extends BaseControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ShipmentDetailsService shipmentDetailsService;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private User user;
    private ShipmentDetailsDto shipmentDetailsDto;

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(1L);
        user.setEmail("user@example.com");
        user.setPassword("password");
        user.setName("user");
        user.setRole(Role.ROLE_ADMIN);

        shipmentDetailsDto = new ShipmentDetailsDto();
        shipmentDetailsDto.setId(100L);
        shipmentDetailsDto.setFirstName("User");
        shipmentDetailsDto.setLastName("Last");
        shipmentDetailsDto.setPhoneNumber("0234567895");
        shipmentDetailsDto.setAddress("123 Main St");
        shipmentDetailsDto.setCity("Cityville");
        shipmentDetailsDto.setPostalCode("12345");
    }

    @Test
    void getShipmentDetails_success_returnsDto() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenReturn(user);
        when(shipmentDetailsService.getLastShipmentDetails(user.getId())).thenReturn(shipmentDetailsDto);

        mockMvc.perform(get("/api/shipment-details")
                        .with(user("user@example.com"))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.address").value("123 Main St"))
                .andExpect(jsonPath("$.city").value("Cityville"))
                .andExpect(jsonPath("$.postalCode").value("12345"));
    }

    @Test
    void getShipmentDetails_userNotFound_returns404() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(get("/api/shipment-details")
                        .with(user("user@example.com")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void getShipmentDetails_noShipment_returns404() throws Exception {
        when(userService.getUserByEmail("user@example.com")).thenReturn(user);
        when(shipmentDetailsService.getLastShipmentDetails(user.getId()))
                .thenThrow(new ShipmentDetailsNotFoundException("Shipment details for user are not found"));

        mockMvc.perform(get("/api/shipment-details")
                        .with(user("user@example.com")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Shipment details for user are not found"));
    }

    @Test
    void addShipmentDetails_success_returnsSavedDto() throws Exception {
        ShipmentDetailsDto newDto = new ShipmentDetailsDto();
        newDto.setFirstName("User");
        newDto.setLastName("Last");
        newDto.setPhoneNumber("0234567895");
        newDto.setAddress("456 New St");
        newDto.setCity("New City");
        newDto.setPostalCode("67890");

        ShipmentDetailsDto savedDto = new ShipmentDetailsDto();
        savedDto.setId(101L);
        savedDto.setFirstName("User");
        savedDto.setLastName("Last");
        savedDto.setPhoneNumber("0234567895");
        savedDto.setAddress("456 New St");
        savedDto.setCity("New City");
        savedDto.setPostalCode("67890");

        when(userService.getUserByEmail("user@example.com")).thenReturn(user);
        when(shipmentDetailsService.addShipmentDetails(user.getId(), newDto)).thenReturn(savedDto);

        mockMvc.perform(post("/api/shipment-details")
                        .with(user("user@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.address").value("456 New St"))
                .andExpect(jsonPath("$.city").value("New City"))
                .andExpect(jsonPath("$.postalCode").value("67890"));
    }

    @Test
    void addShipmentDetails_userNotFound_returns404() throws Exception {
        ShipmentDetailsDto newDto = new ShipmentDetailsDto();
        newDto.setFirstName("User");
        newDto.setLastName("Last");
        newDto.setPhoneNumber("0234567895");
        newDto.setAddress("456 New St");
        newDto.setCity("New City");
        newDto.setPostalCode("67890");

        when(userService.getUserByEmail("user@example.com")).thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(post("/api/shipment-details")
                        .with(user("user@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void addShipmentDetails_invalidRequest_returns400() throws Exception {
        ShipmentDetailsDto invalidDto = new ShipmentDetailsDto();

        when(userService.getUserByEmail("user@example.com")).thenReturn(user);

        mockMvc.perform(post("/api/shipment-details")
                        .with(user("user@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());
    }
}
