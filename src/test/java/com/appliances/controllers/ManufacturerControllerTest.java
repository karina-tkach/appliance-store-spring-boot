package com.appliances.controllers;

import com.appliances.appliance.service.ApplianceService;
import com.appliances.exception.not_found.ManufacturerNotFoundException;
import com.appliances.exception.validation.ManufacturerValidationException;
import com.appliances.manufacturer.controller.ManufacturerController;
import com.appliances.manufacturer.dto.ManufacturerDto;
import com.appliances.manufacturer.service.ManufacturerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ManufacturerController.class)
class ManufacturerControllerTest extends BaseControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApplianceService applianceService;

    @MockBean
    private ManufacturerService manufacturerService;

    @Autowired
    private ObjectMapper objectMapper;

    private ManufacturerDto manufacturer1;
    private ManufacturerDto manufacturer2;

    @BeforeEach
    void setup() {
        manufacturer1 = new ManufacturerDto();
        manufacturer1.setId(1L);
        manufacturer1.setName("Samsung");

        manufacturer2 = new ManufacturerDto();
        manufacturer2.setId(2L);
        manufacturer2.setName("LG");
    }

    @Test
    void getAllManufacturers_returnsPaginatedData() throws Exception {
        when(manufacturerService.getManufacturersWithPagination(nullable(String.class), anyInt(), anyInt()))
                .thenReturn(List.of(manufacturer1, manufacturer2));
        when(manufacturerService.getManufacturersRowsCount(nullable(String.class)))
                .thenReturn(2L);

        mockMvc.perform(get("/api/manufacturers")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.currentPage").value(1));
    }

    @Test
    void getAllManufacturersWithoutPagination_returnsList() throws Exception {
        when(manufacturerService.getManufacturers()).thenReturn(List.of(manufacturer1, manufacturer2));

        mockMvc.perform(get("/api/manufacturers/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getManufacturerById_returnsDto() throws Exception {
        when(manufacturerService.getManufacturerDtoById(1L)).thenReturn(manufacturer1);

        mockMvc.perform(get("/api/manufacturers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Samsung"));
    }

    @Test
    void getManufacturerById_notFound_returns404() throws Exception {
        when(manufacturerService.getManufacturerDtoById(99L))
                .thenThrow(new ManufacturerNotFoundException("Manufacturer not found"));

        mockMvc.perform(get("/api/manufacturers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Manufacturer not found"));
    }

    @Test
    void createManufacturer_returnsCreatedDto() throws Exception {
        ManufacturerDto newManufacturer = new ManufacturerDto();
        newManufacturer.setName("Sony");

        ManufacturerDto saved = new ManufacturerDto();
        saved.setId(3L);
        saved.setName("Sony");

        when(manufacturerService.createManufacturer(any(ManufacturerDto.class))).thenReturn(saved);

        mockMvc.perform(post("/api/manufacturers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newManufacturer)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("Sony"));
    }

    @Test
    void createManufacturer_validationFails_returns400() throws Exception {
        ManufacturerDto invalid = new ManufacturerDto();
        invalid.setName("Samsung");

        when(manufacturerService.createManufacturer(any(ManufacturerDto.class)))
                .thenThrow(new ManufacturerValidationException("Manufacturer with name Samsung already exists"));

        mockMvc.perform(post("/api/manufacturers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Manufacturer with name Samsung already exists"));
    }

    @Test
    void updateManufacturer_returnsUpdatedDto() throws Exception {
        ManufacturerDto updated = new ManufacturerDto();
        updated.setId(1L);
        updated.setName("Samsung Updated");

        when(manufacturerService.updateManufacturerById(eq(1L), any(ManufacturerDto.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/api/manufacturers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Samsung Updated"));
    }

    @Test
    void updateManufacturer_notFound_returns404() throws Exception {
        ManufacturerDto update = new ManufacturerDto();
        update.setName("NonExisting");

        when(manufacturerService.updateManufacturerById(eq(99L), any()))
                .thenThrow(new ManufacturerNotFoundException("Manufacturer not found"));

        mockMvc.perform(put("/api/manufacturers/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Manufacturer not found"));
    }

    @Test
    void deleteManufacturer_success_returnsOk() throws Exception {
        when(applianceService.getCountByManufacturerId(1L)).thenReturn(0L);
        Mockito.doNothing().when(manufacturerService).deleteManufacturerById(1L);

        mockMvc.perform(delete("/api/manufacturers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Manufacturer with id 1 was successfully deleted"));
    }

    @Test
    void deleteManufacturer_hasAppliances_returns400() throws Exception {
        when(applianceService.getCountByManufacturerId(1L)).thenReturn(5L);

        mockMvc.perform(delete("/api/manufacturers/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Manufacturer with id 1 has appliances related, delete them firstly"));
    }
}
