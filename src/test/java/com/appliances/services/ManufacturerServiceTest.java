package com.appliances.services;

import com.appliances.exception.not_found.ManufacturerNotFoundException;
import com.appliances.exception.validation.ManufacturerValidationException;
import com.appliances.manufacturer.dto.ManufacturerDto;
import com.appliances.manufacturer.model.Manufacturer;
import com.appliances.manufacturer.repository.ManufacturerRepository;
import com.appliances.manufacturer.service.ManufacturerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManufacturerServiceTest {
    @Mock
    private ManufacturerRepository repository;

    @Spy
    private ModelMapper modelMapper = new ModelMapper();

    @InjectMocks
    private ManufacturerServiceImpl service;

    private Manufacturer manufacturer;
    private ManufacturerDto manufacturerDto;

    @BeforeEach
    void setUp() {
        manufacturer = new Manufacturer();
        manufacturer.setId(1L);
        manufacturer.setName("Samsung");

        manufacturerDto = new ManufacturerDto();
        manufacturerDto.setId(1L);
        manufacturerDto.setName("Samsung");
    }

    @Test
    void createManufacturer_success() {
        ManufacturerDto newDto = new ManufacturerDto();
        newDto.setName("LG");

        when(repository.existsByName("LG")).thenReturn(false);
        Manufacturer saved = new Manufacturer();
        saved.setId(2L);
        saved.setName("LG");
        when(repository.save(any())).thenReturn(saved);

        ManufacturerDto result = service.createManufacturer(newDto);

        assertNotNull(result.getId());
        assertEquals("LG", result.getName());
        verify(repository).save(any());
    }

    @Test
    void createManufacturer_duplicateName_throwsValidationException() {
        when(repository.existsByName("Samsung")).thenReturn(true);

        ManufacturerValidationException ex = assertThrows(
                ManufacturerValidationException.class,
                () -> service.createManufacturer(manufacturerDto)
        );

        assertEquals("Manufacturer with name Samsung already exists", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void updateManufacturerById_success() {
        ManufacturerDto updateDto = new ManufacturerDto();
        updateDto.setName("Samsung Updated");

        when(repository.findById(1L)).thenReturn(Optional.of(manufacturer));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ManufacturerDto updated = service.updateManufacturerById(1L, updateDto);

        assertEquals("Samsung Updated", updated.getName());
    }

    @Test
    void updateManufacturerById_notFound_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ManufacturerNotFoundException ex = assertThrows(
                ManufacturerNotFoundException.class,
                () -> service.updateManufacturerById(99L, manufacturerDto)
        );

        assertEquals("Manufacturer not found", ex.getMessage());
    }

    @Test
    void deleteManufacturerById_callsRepository() {
        doNothing().when(repository).deleteById(1L);
        service.deleteManufacturerById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void getManufacturersWithPagination_noSearch() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name").ascending());
        Page<Manufacturer> page = new PageImpl<>(List.of(manufacturer), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(page);

        List<ManufacturerDto> result = service.getManufacturersWithPagination(null, 1, 10);

        assertEquals(1, result.size());
        assertEquals("Samsung", result.get(0).getName());
    }

    @Test
    void getManufacturersWithPagination_withSearch() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name").ascending());
        Page<Manufacturer> page = new PageImpl<>(List.of(manufacturer), pageable, 1);
        when(repository.findByNameContainingIgnoreCase("Sam", pageable)).thenReturn(page);

        List<ManufacturerDto> result = service.getManufacturersWithPagination("Sam", 1, 10);

        assertEquals(1, result.size());
        assertEquals("Samsung", result.get(0).getName());
    }

    @Test
    void getManufacturersRowsCount_noSearch() {
        when(repository.count()).thenReturn(5L);

        long count = service.getManufacturersRowsCount(null);
        assertEquals(5L, count);
    }

    @Test
    void getManufacturersRowsCount_withSearch() {
        when(repository.countByNameContainingIgnoreCase("Sam")).thenReturn(1L);

        long count = service.getManufacturersRowsCount("Sam");
        assertEquals(1L, count);
    }

    @Test
    void getManufacturerDtoById_success() {
        when(repository.findById(1L)).thenReturn(Optional.of(manufacturer));

        ManufacturerDto dto = service.getManufacturerDtoById(1L);
        assertEquals("Samsung", dto.getName());
    }

    @Test
    void getManufacturerDtoById_notFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ManufacturerNotFoundException ex = assertThrows(
                ManufacturerNotFoundException.class,
                () -> service.getManufacturerDtoById(99L)
        );
        assertEquals("Manufacturer not found", ex.getMessage());
    }

    @Test
    void getManufacturers_returnsAll() {
        when(repository.findAll(Sort.by("name").ascending())).thenReturn(List.of(manufacturer));

        List<ManufacturerDto> result = service.getManufacturers();
        assertEquals(1, result.size());
        assertEquals("Samsung", result.get(0).getName());
    }
}
