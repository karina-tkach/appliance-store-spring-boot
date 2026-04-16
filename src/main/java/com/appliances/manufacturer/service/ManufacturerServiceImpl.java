package com.appliances.manufacturer.service;

import com.appliances.exception.not_found.ManufacturerNotFoundException;
import com.appliances.exception.validation.ManufacturerValidationException;
import com.appliances.manufacturer.dto.ManufacturerDto;
import com.appliances.manufacturer.model.Manufacturer;
import com.appliances.manufacturer.repository.ManufacturerRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class ManufacturerServiceImpl implements ManufacturerService {
    private final ManufacturerRepository repository;
    private final ModelMapper modelMapper;

    @Override
    public ManufacturerDto createManufacturer(ManufacturerDto dto) {
        if(repository.existsByName(dto.getName())) {
            throw new ManufacturerValidationException("Manufacturer with name " + dto.getName() + " already exists");
        }

        dto.setId(null);
        Manufacturer manufacturer = modelMapper.map(dto, Manufacturer.class);
        Manufacturer saved = repository.save(manufacturer);
        return modelMapper.map(saved, ManufacturerDto.class);
    }

    @Override
    public ManufacturerDto updateManufacturerById(Long id, ManufacturerDto dto) {
        Manufacturer manufacturer = repository.findById(id)
                .orElseThrow(() -> new ManufacturerNotFoundException("Manufacturer not found"));

        manufacturer.setName(dto.getName());

        Manufacturer updated = repository.save(manufacturer);
        return modelMapper.map(updated, ManufacturerDto.class);
    }

    @Override
    public void deleteManufacturerById(Long id) {
        repository.deleteById(id);
    }

    @Override
    public List<ManufacturerDto> getManufacturersWithPagination(String search, int pageNumber, int limit) {
        Pageable pageable = PageRequest.of(
                pageNumber-1,
                limit,
                Sort.by("name").ascending()
        );

        if (search == null || search.isBlank()) {
            return repository.findAll(pageable).getContent()
                    .stream()
                    .map(m -> modelMapper.map(m, ManufacturerDto.class))
                    .toList();
        }

        return repository
                .findByNameContainingIgnoreCase(search, pageable).getContent()
                .stream()
                .map(m -> modelMapper.map(m, ManufacturerDto.class))
                .toList();
    }

    @Override
    public long getManufacturersRowsCount(String search) {
        if (search == null || search.isBlank()) {
            return repository.count();
        }

        return repository.countByNameContainingIgnoreCase(search);
    }

    @Override
    public List<ManufacturerDto> getManufacturers() {
        return repository.findAll(Sort.by("name").ascending())
                .stream()
                .map(m -> modelMapper.map(m, ManufacturerDto.class))
                .toList();
    }

    @Override
    public Manufacturer getManufacturerById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ManufacturerNotFoundException("Manufacturer not found"));
    }

    @Override
    public ManufacturerDto getManufacturerDtoById(Long id) {
        Manufacturer manufacturer = repository.findById(id).orElseThrow(() -> new ManufacturerNotFoundException("Manufacturer not found"));
        return modelMapper.map(manufacturer, ManufacturerDto.class);
    }
}
