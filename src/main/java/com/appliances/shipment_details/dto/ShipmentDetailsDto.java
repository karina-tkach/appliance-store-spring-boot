package com.appliances.shipment_details.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ShipmentDetailsDto {
    private Long id;
    @NotBlank(message = "First name is mandatory")
    @Size(min = 2, max = 30, message
            = "First name must be between 2 and 30 characters")
    @Pattern(regexp = "^[A-ZА-ЯЄЇҐІ][a-zа-яєґії]+(?: [A-ZА-ЯҐЄЇІ][a-zа-яєґїі]*)?$", message = "First name must have valid characters")
    private String firstName;
    @NotBlank(message = "Last name is mandatory")
    @Size(min = 2, max = 30, message
            = "Last name must be between 2 and 30 characters")
    @Pattern(regexp = "^[A-ZА-ЯЄЇҐІ][a-zа-яєґії]+(?: [A-ZА-ЯҐЄЇІ][a-zа-яєґїі]*)?$", message = "Last name must have valid characters")
    private String lastName;
    @NotBlank(message = "Phone number is mandatory")
    @Pattern(regexp = "^(?:\\+380|380|0)\\d{9}$", message = "Phone number must be in format +380XXXXXXXXX/380XXXXXXXXX/0XXXXXXXXX")
    private String phoneNumber;
    @NotBlank(message = "City is mandatory")
    @Size(min = 2, max = 100, message = "City must be between 2 and 100 characters")
    private String city;
    @NotBlank(message = "Postal code is mandatory")
    @Pattern(regexp = "\\d{5}", message = "Postal code must be exactly 5 digits")
    private String postalCode;
    @NotBlank(message = "Address is mandatory")
    @Size(min = 2, max = 200, message = "City must be between 2 and 200 characters")
    private String address;
}
