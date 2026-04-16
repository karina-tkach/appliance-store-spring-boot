package com.appliances.manufacturer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ManufacturerDto {
    private Long id;
    @NotBlank(message = "Manufacturer name is mandatory")
    @Size(min = 1, max = 30, message = "Manufacturer name must be 1 to 30 characters")
    private String name;
}
