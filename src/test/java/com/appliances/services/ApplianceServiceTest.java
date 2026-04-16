package com.appliances.services;

import com.appliances.appliance.dto.ApplianceDto;
import com.appliances.appliance.model.Appliance;
import com.appliances.appliance.model.Category;
import com.appliances.appliance.model.PowerType;
import com.appliances.appliance.repository.ApplianceRepository;
import com.appliances.appliance.service.ApplianceServiceImpl;
import com.appliances.exception.not_found.ApplianceNotFoundException;
import com.appliances.exception.validation.ApplianceValidationException;
import com.appliances.manufacturer.dto.ManufacturerDto;
import com.appliances.manufacturer.model.Manufacturer;
import com.appliances.manufacturer.service.ManufacturerService;
import com.appliances.s3.service.S3Service;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;

import org.springframework.mock.web.MockMultipartFile;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplianceServiceTest {

    @Mock
    private ApplianceRepository repository;

    @Mock
    private ManufacturerService manufacturerService;

    @Mock
    private S3Service s3Service;

    @Spy
    private ModelMapper modelMapper = new ModelMapper();

    @InjectMocks
    private ApplianceServiceImpl service;

    @Test
    void createAppliance_success() throws Exception {
        Manufacturer manufacturer = new Manufacturer(1L, "Samsung");
        ApplianceDto dto = new ApplianceDto();
        dto.setName("Smart Fridge");
        dto.setCategory(Category.BIG);
        dto.setModelCode("FRIDGE2026");
        dto.setPowerType(PowerType.AC220);
        dto.setCharacteristic("Energy efficient");
        dto.setDescription("A modern smart fridge with WiFi connectivity and large capacity.");
        dto.setPower(500);
        dto.setPrice(BigDecimal.valueOf(1200.50));
        dto.setQuantityAvailable(10);
        dto.setManufacturer(new ManufacturerDto() {{
            setId(1L);
            setName("Samsung");
        }});

        MockMultipartFile image = new MockMultipartFile("image", "fridge.png", "image/png", "data".getBytes());

        when(s3Service.uploadFile(image, "products")).thenReturn("https://s3.fake/products/fridge.png");
        when(manufacturerService.getManufacturerById(1L)).thenReturn(manufacturer);
        when(repository.save(any())).thenAnswer(invocation -> {
            Appliance a = invocation.getArgument(0);
            a.setId(100L);
            return a;
        });

        ApplianceDto result = service.createAppliance(dto, image);

        assertEquals("Smart Fridge", result.getName());
        assertEquals("https://s3.fake/products/fridge.png", result.getImageUrl());
        assertEquals(100L, result.getId());
    }

    @Test
    void createAppliance_emptyImage_throwsException() {
        ApplianceDto dto = new ApplianceDto();
        assertThrows(ApplianceValidationException.class, () -> service.createAppliance(dto, null));
    }

    @Test
    void createAppliance_invalidImageType_throwsException() {
        ApplianceDto dto = new ApplianceDto();
        MockMultipartFile badImage = new MockMultipartFile("image", "file.txt", "text/plain", "data".getBytes());

        assertThrows(ApplianceValidationException.class, () -> service.createAppliance(dto, badImage));
    }

    @Test
    void getApplianceById_found() {
        Manufacturer manufacturer = new Manufacturer(1L, "LG");
        Appliance appliance = new Appliance(
                50L, "Microwave", Category.SMALL, "MICRO2026",
                manufacturer, PowerType.AC110, "Compact microwave oven",
                "A small microwave suitable for apartments and offices.",
                "https://s3.fake/products//microwave.png", 1200, BigDecimal.valueOf(200.00), 5
        );

        when(repository.findById(50L)).thenReturn(Optional.of(appliance));

        ApplianceDto dto = service.getApplianceById(50L);

        assertEquals("Microwave", dto.getName());
        assertEquals("LG", dto.getManufacturer().getName());
    }

    @Test
    void getApplianceById_notFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ApplianceNotFoundException.class, () -> service.getApplianceById(1L));
    }

    @Test
    void updateApplianceById_success() throws Exception {
        Manufacturer manufacturer = new Manufacturer(1L, "Bosch");
        Appliance existing = new Appliance(1L, "Old Fridge", Category.BIG, "OLD12345", manufacturer,
                PowerType.AC220, "Old characteristic", "Old description",
                "https://s3.fake/products/old.png", 400, BigDecimal.valueOf(800), 2);

        ApplianceDto dto = new ApplianceDto();
        dto.setName("Updated Fridge");
        dto.setCategory(Category.BIG);
        dto.setModelCode("NEW12345");
        dto.setPowerType(PowerType.AC220);
        dto.setCharacteristic("New characteristic");
        dto.setDescription("Updated description for fridge");
        dto.setPower(450);
        dto.setPrice(BigDecimal.valueOf(900));
        dto.setQuantityAvailable(5);
        dto.setManufacturer(new ManufacturerDto() {{
            setId(1L);
            setName("Bosch");
        }});

        MockMultipartFile image = new MockMultipartFile("image", "fridge.png", "image/png", "data".getBytes());

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(manufacturerService.getManufacturerById(1L)).thenReturn(manufacturer);
        when(s3Service.uploadFile(image, "products")).thenReturn("https://s3.fake/products/new.png");
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ApplianceDto updated = service.updateApplianceById(1L, dto, image);

        assertEquals("Updated Fridge", updated.getName());
        assertEquals("https://s3.fake/products/new.png", updated.getImageUrl());
    }

    @Test
    void updateApplianceById_withoutNewImage_keepsOldImage() {
        Manufacturer manufacturer = new Manufacturer(1L, "Bosch");
        Appliance existing = new Appliance(1L, "Old Fridge", Category.BIG, "OLD12345", manufacturer,
                PowerType.AC220, "Old characteristic", "Description", "https://s3.fake/products/old.png",
                400, BigDecimal.valueOf(800), 2);

        ApplianceDto dto = new ApplianceDto();
        dto.setName("Updated Fridge");
        dto.setCategory(Category.BIG);
        dto.setModelCode("NEW12345");
        dto.setPowerType(PowerType.AC220);
        dto.setCharacteristic("New characteristic");
        dto.setDescription("Updated description for fridge");
        dto.setPower(450);
        dto.setPrice(BigDecimal.valueOf(900));
        dto.setQuantityAvailable(5);
        dto.setManufacturer(new ManufacturerDto() {{
            setId(1L);
            setName("Bosch");
        }});

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(manufacturerService.getManufacturerById(1L)).thenReturn(manufacturer);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ApplianceDto updated = service.updateApplianceById(1L, dto, null);

        assertEquals("Updated Fridge", updated.getName());
        assertEquals("https://s3.fake/products/old.png", updated.getImageUrl());
    }

    @Test
    void deleteApplianceById_success() {
        Manufacturer manufacturer = new Manufacturer(2L, "Bosch");
        Appliance appliance = new Appliance();
        appliance.setId(10L);
        appliance.setImageUrl("https://s3.fake/bosch.png");
        appliance.setManufacturer(manufacturer);

        when(repository.findById(10L)).thenReturn(Optional.of(appliance));
        doNothing().when(s3Service).deleteFile("bosch.png");
        doNothing().when(repository).deleteById(10L);

        service.deleteApplianceById(10L);

        verify(s3Service).deleteFile("bosch.png");
        verify(repository).deleteById(10L);
    }

    @Test
    void deleteApplianceById_s3ThrowsIOException_stillDeletesFromRepo() {
        Manufacturer manufacturer = new Manufacturer(2L, "Bosch");
        Appliance appliance = new Appliance();
        appliance.setId(10L);
        appliance.setImageUrl("https://s3.fake/bosch.png");
        appliance.setManufacturer(manufacturer);

        when(repository.findById(10L)).thenReturn(Optional.of(appliance));
        doThrow(new RuntimeException()).when(s3Service).deleteFile("bosch.png");
        doNothing().when(repository).deleteById(10L);

        assertDoesNotThrow(() -> service.deleteApplianceById(10L));

        verify(repository).deleteById(10L);
    }

    @Test
    void getAllAppliances_success() {
        Manufacturer manufacturer = new Manufacturer(1L, "Samsung");
        Appliance appliance = new Appliance(1L, "Smart Fridge", Category.BIG, "FRIDGE2026", manufacturer,
                PowerType.AC220, "Energy efficient", "A modern fridge", "url", 500, BigDecimal.valueOf(1200), 10);

        Page<Appliance> page = new PageImpl<>(List.of(appliance));
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        List<ApplianceDto> appliances = service.getAllAppliances(1, 10, "", List.of(), List.of(), List.of(), "name,ASC");

        assertEquals(1, appliances.size());
        assertEquals("Smart Fridge", appliances.get(0).getName());
    }

    @Test
    void getAllAppliances_withFiltersAndPagination_returnsDtos() {
        Manufacturer manufacturer = new Manufacturer(1L, "Samsung");
        Appliance appliance1 = new Appliance(1L, "Smart Fridge", Category.BIG, "FRIDGE2026",
                manufacturer, PowerType.AC220, "Energy efficient",
                "A modern fridge with WiFi connectivity", "url1", 500, BigDecimal.valueOf(1200), 10);
        Appliance appliance2 = new Appliance(2L, "Smart Oven", Category.MEDIUM, "OVEN2026",
                manufacturer, PowerType.AC220, "Fast heating",
                "A modern oven with smart functions", "url2", 300, BigDecimal.valueOf(800), 5);

        Page<Appliance> page = new PageImpl<>(List.of(appliance1, appliance2));

        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        List<ApplianceDto> result = service.getAllAppliances(
                1,
                10,
                "Smart",
                List.of(Category.BIG, Category.MEDIUM),
                List.of(PowerType.AC220),
                List.of("Samsung"),
                "name,ASC"
        );

        assertEquals(2, result.size());
        assertEquals("Smart Fridge", result.get(0).getName());
        assertEquals("Smart Oven", result.get(1).getName());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findAll(any(Specification.class), pageableCaptor.capture());

        Pageable pageableUsed = pageableCaptor.getValue();
        assertEquals(0, pageableUsed.getPageNumber());
        assertEquals(10, pageableUsed.getPageSize());
        assertEquals("name", pageableUsed.getSort().getOrderFor("name").getProperty());
        assertEquals(Sort.Direction.ASC, pageableUsed.getSort().getOrderFor("name").getDirection());
    }

    @Test
    void getAllAppliances_returnsAllOrFilteredBasedOnSearch() {
        Manufacturer samsung = new Manufacturer(1L, "Samsung");
        Manufacturer lg = new Manufacturer(2L, "LG");

        Appliance appliance1 = new Appliance(1L, "Smart Fridge", Category.BIG, "FRIDGE2026",
                samsung, PowerType.AC220, "Energy efficient",
                "A modern fridge", "url1", 500, BigDecimal.valueOf(1200), 10);
        Appliance appliance2 = new Appliance(2L, "Microwave Oven", Category.MEDIUM, "MICRO2026",
                lg, PowerType.AC110, "Compact heating",
                "A microwave", "url2", 800, BigDecimal.valueOf(200), 5);
        Appliance appliance3 = new Appliance(3L, "Toaster", Category.SMALL, "TOAST2026",
                samsung, PowerType.AC220, "Fast toast",
                "A toaster", "url3", 300, BigDecimal.valueOf(50), 15);

        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenAnswer(invocation -> {
                    Pageable pageable = invocation.getArgument(1);

                    if (pageable.getPageSize() == 10) {
                        return new PageImpl<>(List.of(appliance1, appliance2, appliance3));
                    } else {
                        return new PageImpl<>(List.of(appliance1));
                    }
                });

        List<ApplianceDto> allResult = service.getAllAppliances(
                1, 10, "", List.of(), List.of(), List.of(), "name,ASC"
        );

        assertEquals(3, allResult.size());

        List<ApplianceDto> filteredResult = service.getAllAppliances(
                1, 5, "Smart Fridge", List.of(Category.BIG), List.of(PowerType.AC220), List.of("Samsung"), "name,DESC"
        );

        assertEquals(1, filteredResult.size());
        assertEquals("Smart Fridge", filteredResult.get(0).getName());
    }



    @Test
    void getAppliancesRowsCount_success() {
        when(repository.count(any(Specification.class))).thenReturn(5L);

        long count = service.getAppliancesRowsCount("", List.of(), List.of(), List.of());

        assertEquals(5L, count);
    }

    @Test
    void getCountByManufacturerId_success() {
        when(repository.countByManufacturerId(1L)).thenReturn(3L);

        long count = service.getCountByManufacturerId(1L);

        assertEquals(3L, count);
    }
}
