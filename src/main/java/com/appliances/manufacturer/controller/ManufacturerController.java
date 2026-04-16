package com.appliances.manufacturer.controller;

import com.appliances.appliance.service.ApplianceService;
import com.appliances.manufacturer.dto.ManufacturerDto;
import com.appliances.manufacturer.service.ManufacturerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manufacturers")
@RequiredArgsConstructor
public class ManufacturerController {
    private final ManufacturerService manufacturerService;
    private final ApplianceService applianceService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllManufacturers(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {

        List<ManufacturerDto> manufacturerDtos = manufacturerService
                .getManufacturersWithPagination(search, page, pageSize);
        long rows = manufacturerService.getManufacturersRowsCount(search);

        Map<String, Object> response = new HashMap<>();
        response.put("data", manufacturerDtos);
        response.put("currentPage", page);
        response.put("pageSize", pageSize);
        response.put("totalPages", (long) Math.ceil(rows / (float) pageSize));

        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    public ResponseEntity<List<ManufacturerDto>> getAllManufacturersWithoutPagination() {
        List<ManufacturerDto> manufacturerDtos = manufacturerService
                .getManufacturers();

        return ResponseEntity.ok(manufacturerDtos);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping("/{id}")
    public ResponseEntity<ManufacturerDto> getManufacturer(
            @PathVariable Long id) {
        return ResponseEntity.ok(manufacturerService.getManufacturerDtoById(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping
    public ResponseEntity<ManufacturerDto> createManufacturer(@Valid @RequestBody ManufacturerDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(manufacturerService.createManufacturer(dto));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PutMapping("/{id}")
    public ResponseEntity<ManufacturerDto> updateManufacturer(
            @PathVariable Long id,
            @Valid @RequestBody ManufacturerDto dto
    ) {
        return ResponseEntity.ok(manufacturerService.updateManufacturerById(id, dto));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteManufacturer(@PathVariable Long id) {
        Long count = applianceService.getCountByManufacturerId(id);
        if (count > 0) {
            return ResponseEntity.badRequest().body(Map.of("message", String.format("Manufacturer with id %d has appliances related, delete them firstly", id)));
        }
        manufacturerService.deleteManufacturerById(id);
        return ResponseEntity.ok(Map.of("message", String.format("Manufacturer with id %d was successfully deleted", id)));
    }
}
