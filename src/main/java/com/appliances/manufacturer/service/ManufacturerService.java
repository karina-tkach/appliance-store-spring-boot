package com.appliances.manufacturer.service;

import com.appliances.manufacturer.dto.ManufacturerDto;
import com.appliances.manufacturer.model.Manufacturer;

import java.util.List;

public interface ManufacturerService {
    ManufacturerDto createManufacturer(ManufacturerDto dto);
    ManufacturerDto updateManufacturerById(Long id, ManufacturerDto dto);
    void deleteManufacturerById(Long id);
    List<ManufacturerDto> getManufacturersWithPagination(String search, int pageNumber, int limit);
    long getManufacturersRowsCount(String search);
    List<ManufacturerDto> getManufacturers();
    Manufacturer getManufacturerById(Long id);
    ManufacturerDto getManufacturerDtoById(Long id);
}
