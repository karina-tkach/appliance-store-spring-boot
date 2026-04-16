package com.appliances.appliance.dto;

import com.appliances.appliance.model.Category;
import com.appliances.appliance.model.PowerType;
import com.appliances.manufacturer.dto.ManufacturerDto;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ApplianceDto {
    private Long id;
    @NotBlank(message = "Appliance name is mandatory")
    @Size(min = 1, max = 50, message = "Name must be 1 to 50 characters")
    private String name;
    @NotNull(message = "Category is mandatory")
    private Category category;
    @NotBlank(message = "Model code is mandatory")
    @Size(min = 8, max = 15, message = "Model code must be 8 to 15 characters")
    private String modelCode;
    @NotNull(message = "Manufacturer is mandatory")
    private ManufacturerDto manufacturer;
    @NotNull(message = "Power type is mandatory")
    private PowerType powerType;
    @NotBlank(message = "Characteristic is mandatory")
    @Size(min = 5, max = 50, message = "Characteristic must be 5 to 50 characters")
    private String characteristic;
    @NotBlank(message = "Description is mandatory")
    @Size(min = 30, max = 600, message = "Description must be 30 to 600 characters")
    private String description;
    private String imageUrl;
    @NotNull(message = "Power is mandatory")
    @Min(value = 1, message = "Power must be greater than 0")
    @Max(value = 10_000, message = "Power must be less than 10 000")
    private Integer power;
    @NotNull(message = "Price is mandatory")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @DecimalMax(value = "100000.00", message = "Price must be less than 100 000")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal price;
    @NotNull(message = "Quantity is mandatory")
    @Min(value = 0, message = "Quantity must be positive")
    @Max(value = 1000, message = "Quantity must be less than 1000")
    private Integer quantityAvailable;
}
