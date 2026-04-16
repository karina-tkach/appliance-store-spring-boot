package com.appliances.controllers;

import com.appliances.appliance.controller.ApplianceController;
import com.appliances.appliance.dto.ApplianceDto;
import com.appliances.appliance.model.Category;
import com.appliances.appliance.model.PowerType;
import com.appliances.appliance.service.ApplianceService;
import com.appliances.exception.not_found.ApplianceNotFoundException;
import com.appliances.exception.validation.ApplianceValidationException;
import com.appliances.manufacturer.dto.ManufacturerDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(ApplianceController.class)
class ApplianceControllerTest extends BaseControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApplianceService applianceService;

    @Autowired
    private ObjectMapper objectMapper;

    private ApplianceDto appliance1, appliance2, appliance3;

    @BeforeEach
    void setup() {
        ManufacturerDto manufacturer = new ManufacturerDto();
        manufacturer.setId(1L);
        manufacturer.setName("Manufacturer1");

        appliance1 = new ApplianceDto();
        appliance1.setId(1L);
        appliance1.setName("Smart Fridge");
        appliance1.setCategory(Category.BIG);
        appliance1.setModelCode("FRIDGE2026");
        appliance1.setPowerType(PowerType.AC220);
        appliance1.setCharacteristic("Energy efficient");
        appliance1.setDescription("A modern fridge with WiFi connectivity");
        appliance1.setPower(500);
        appliance1.setPrice(BigDecimal.valueOf(1200));
        appliance1.setQuantityAvailable(10);
        appliance1.setManufacturer(manufacturer);

        appliance2 = new ApplianceDto();
        appliance2.setId(2L);
        appliance2.setName("Microwave Oven");
        appliance2.setCategory(Category.MEDIUM);
        appliance2.setModelCode("MICRO2026");
        appliance2.setPowerType(PowerType.AC110);
        appliance2.setCharacteristic("Compact heating");
        appliance2.setDescription("A microwave suitable for small kitchens");
        appliance2.setPower(800);
        appliance2.setPrice(BigDecimal.valueOf(200));
        appliance2.setQuantityAvailable(5);
        appliance2.setManufacturer(manufacturer);

        appliance3 = new ApplianceDto();
        appliance3.setId(3L);
        appliance3.setName("Toaster");
        appliance3.setCategory(Category.SMALL);
        appliance3.setModelCode("TOAST2026");
        appliance3.setPowerType(PowerType.AC220);
        appliance3.setCharacteristic("Fast toast");
        appliance3.setDescription("A small toaster with smart timer");
        appliance3.setPower(300);
        appliance3.setPrice(BigDecimal.valueOf(50));
        appliance3.setQuantityAvailable(15);
        appliance3.setManufacturer(manufacturer);
    }

    @Test
    void getAllAppliances_returnsData() throws Exception {
        when(applianceService.getAllAppliances(anyInt(), anyInt(),
                nullable(String.class),
                isNull(),
                isNull(),
                isNull(), anyString()))
                .thenReturn(List.of(appliance1));
        when(applianceService.getAppliancesRowsCount(nullable(String.class),
                isNull(),
                isNull(),
                isNull()))
                .thenReturn(1L);

        mockMvc.perform(get("/api/appliances")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("Smart Fridge"))
                .andExpect(jsonPath("$.currentPage").value(1))
                .andExpect(jsonPath("$.pageSize").value(10))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getApplianceById_returnsDto() throws Exception {
        when(applianceService.getApplianceById(1L)).thenReturn(appliance1);

        mockMvc.perform(get("/api/appliances/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Smart Fridge"));
    }

    @Test
    void createAppliance_returnsCreatedDto() throws Exception {
        MockMultipartFile applianceJson = new MockMultipartFile(
                "appliance", "",
                "application/json",
                objectMapper.writeValueAsBytes(appliance1)
        );

        MockMultipartFile imageFile = new MockMultipartFile(
                "image", "fridge.png", "image/png", "data".getBytes()
        );

        when(applianceService.createAppliance(any(ApplianceDto.class), any())).thenReturn(appliance1);

        mockMvc.perform(multipart("/api/appliances")
                        .file(applianceJson)
                        .file(imageFile)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Smart Fridge"));
    }

    @Test
    void updateAppliance_returnsUpdatedDto() throws Exception {
        MockMultipartFile applianceJson = new MockMultipartFile(
                "appliance", "",
                "application/json",
                objectMapper.writeValueAsBytes(appliance1)
        );

        MockMultipartFile imageFile = new MockMultipartFile(
                "image", "fridge.png", "image/png", "data".getBytes()
        );

        when(applianceService.updateApplianceById(eq(1L), any(ApplianceDto.class), any()))
                .thenReturn(appliance1);

        mockMvc.perform(multipart("/api/appliances/1")
                        .file(applianceJson)
                        .file(imageFile)
                        .with(request -> { request.setMethod("PUT"); return request; }) // override POST to PUT
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Smart Fridge"));
    }

    @Test
    void deleteAppliance_returnsMessage() throws Exception {
        Mockito.doNothing().when(applianceService).deleteApplianceById(1L);

        mockMvc.perform(delete("/api/appliances/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Appliance with id 1 was successfully deleted"));
    }

    @Test
    void getAllAppliances_returnsAllOrFiltered() throws Exception {
        when(applianceService.getAllAppliances(eq(1), eq(10), nullable(String.class), isNull(), isNull(), isNull(), eq("name,asc")))
                .thenReturn(List.of(appliance1, appliance2, appliance3));
        when(applianceService.getAppliancesRowsCount(nullable(String.class), isNull(), isNull(), isNull()))
                .thenReturn(3L);

        mockMvc.perform(get("/api/appliances")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.totalPages").value(1));

        when(applianceService.getAllAppliances(eq(1), eq(5), eq("Smart Fridge"),
                eq(List.of(Category.BIG)), eq(List.of(PowerType.AC220)), eq(List.of("Samsung")), eq("name,desc")))
                .thenReturn(List.of(appliance1));
        when(applianceService.getAppliancesRowsCount(eq("Smart Fridge"),
                eq(List.of(Category.BIG)), eq(List.of(PowerType.AC220)), eq(List.of("Samsung"))))
                .thenReturn(1L);

        mockMvc.perform(get("/api/appliances")
                        .param("page", "1")
                        .param("pageSize", "5")
                        .param("search", "Smart Fridge")
                        .param("categories", "BIG")
                        .param("powerTypes", "AC220")
                        .param("manufacturerNames", "Samsung")
                        .param("sort", "name,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("Smart Fridge"))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getApplianceById_serviceThrowsNotFound_returns404() throws Exception {
        when(applianceService.getApplianceById(99L)).thenThrow(new ApplianceNotFoundException("Appliance not found"));

        mockMvc.perform(get("/api/appliances/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Appliance not found"));
    }

    @Test
    void createAppliance_serviceThrowsValidationException_returns400() throws Exception {
        MockMultipartFile applianceJson = new MockMultipartFile(
                "appliance", "", "application/json", objectMapper.writeValueAsBytes(appliance1)
        );
        MockMultipartFile image = new MockMultipartFile(
                "image", "file.png", "image/png", "data".getBytes()
        );

        when(applianceService.createAppliance(any(ApplianceDto.class), any()))
                .thenThrow(new ApplianceValidationException("Invalid appliance"));

        mockMvc.perform(multipart("/api/appliances")
                        .file(applianceJson)
                        .file(image)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid appliance"));
    }
}

