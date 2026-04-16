package com.appliances.appliance.controller;

import com.appliances.appliance.dto.ApplianceDto;
import com.appliances.appliance.model.Category;
import com.appliances.appliance.model.PowerType;
import com.appliances.appliance.service.ApplianceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appliances")
@RequiredArgsConstructor
public class ApplianceController {
    private final ApplianceService applianceService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllAppliances(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,

            @RequestParam(required = false) String search,

            @RequestParam(required = false) List<Category> categories,
            @RequestParam(required = false) List<PowerType> powerTypes,
            @RequestParam(required = false) List<String> manufacturerNames,

            @RequestParam(defaultValue = "name,asc") String sort) {

        List<ApplianceDto> applianceDtos = applianceService
                .getAllAppliances(page, pageSize, search, categories, powerTypes, manufacturerNames, sort);
        long rows = applianceService.getAppliancesRowsCount(search, categories, powerTypes, manufacturerNames);

        Map<String, Object> response = new HashMap<>();
        response.put("data", applianceDtos);
        response.put("currentPage", page);
        response.put("pageSize", pageSize);
        response.put("totalPages", (long) Math.ceil(rows / (float) pageSize));

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplianceDto> getAppliance(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(applianceService.getApplianceById(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ApplianceDto> createAppliance(@Valid @RequestPart("appliance") ApplianceDto dto,
                                                        @RequestParam(value = "image", required = true) MultipartFile image) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applianceService.createAppliance(dto, image));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<ApplianceDto> updateAppliance(
            @PathVariable Long id,
            @Valid @RequestPart("appliance") ApplianceDto dto,
            @RequestParam(value = "image", required = false) MultipartFile image
    ) {
        return ResponseEntity.ok(applianceService.updateApplianceById(id, dto, image));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAppliance(@PathVariable Long id) {
        applianceService.deleteApplianceById(id);
        return ResponseEntity.ok(Map.of("message", String.format("Appliance with id %d was successfully deleted", id)));
    }
}
