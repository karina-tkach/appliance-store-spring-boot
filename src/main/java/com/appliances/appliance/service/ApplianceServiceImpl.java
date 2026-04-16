package com.appliances.appliance.service;

import com.appliances.appliance.dto.ApplianceDto;
import com.appliances.appliance.model.Appliance;
import com.appliances.appliance.model.Category;
import com.appliances.appliance.model.PowerType;
import com.appliances.appliance.repository.ApplianceRepository;
import com.appliances.exception.not_found.ApplianceNotFoundException;
import com.appliances.exception.validation.ApplianceValidationException;
import com.appliances.manufacturer.model.Manufacturer;
import com.appliances.manufacturer.service.ManufacturerService;
import com.appliances.s3.service.S3Service;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URL;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplianceServiceImpl implements ApplianceService {
    private final S3Service s3Service;
    private final ApplianceRepository repository;
    private final ModelMapper modelMapper;
    private final ManufacturerService manufacturerService;

    @Override
    public ApplianceDto createAppliance(ApplianceDto dto, MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new ApplianceValidationException("Appliance image is empty");
        }

        String url = saveImageToS3(image);

        dto.setId(null);
        dto.setImageUrl(url);
        Appliance appliance = modelMapper.map(dto, Appliance.class);
        Manufacturer manufacturer = manufacturerService.getManufacturerById(
                dto.getManufacturer().getId());

        appliance.setManufacturer(manufacturer);

        Appliance saved = repository.save(appliance);
        return modelMapper.map(saved, ApplianceDto.class);
    }

    @Override
    public ApplianceDto updateApplianceById(Long id, ApplianceDto dto, MultipartFile image) {
        Appliance appliance = repository.findById(id)
                .orElseThrow(() -> new ApplianceNotFoundException("Appliance not found"));

        String url = null;
        if (image != null && !image.isEmpty()) {
            url = saveImageToS3(image);
        }


        Appliance updatedAppliance = modelMapper.map(dto, Appliance.class);
        Manufacturer manufacturer = manufacturerService.getManufacturerById(
                dto.getManufacturer().getId());
        updatedAppliance.setManufacturer(manufacturer);
        updatedAppliance.setId(id);
        updatedAppliance.setImageUrl(url== null ? appliance.getImageUrl() : url);

        Appliance updated = repository.save(updatedAppliance);
        return modelMapper.map(updated, ApplianceDto.class);
    }

    @Override
    public void deleteApplianceById(Long id) {
        Appliance saved = repository.findById(id).orElseThrow(() -> new ApplianceNotFoundException("Appliance not found"));
        try {
            s3Service.deleteFile(new URL(saved.getImageUrl()).getPath().substring(1));
        }
        catch (Exception e) {
        }
        repository.deleteById(id);
    }

    @Override
    public ApplianceDto getApplianceById(Long id) {
        Appliance appliance = repository.findById(id).orElseThrow(() -> new ApplianceNotFoundException("Appliance not found"));
        return modelMapper.map(appliance, ApplianceDto.class);
    }

    @Override
    public List<ApplianceDto> getAllAppliances(int pageNumber, int pageSize, String search, List<Category> categories, List<PowerType> powerTypes, List<String> manufacturerNames, String sort) {
        Specification<Appliance> spec = createSpecification(search, categories, powerTypes, manufacturerNames);

        String[] parts = sort.split(",");
        Sort sortObj = Sort.by(Sort.Direction.fromString(parts[1]), parts[0]);
        Pageable pageable = PageRequest.of(pageNumber-1, pageSize, sortObj);

        return repository.findAll(spec, pageable).getContent()
                .stream()
                .map(m -> modelMapper.map(m, ApplianceDto.class))
                .toList();
    }

    @Override
    public long getAppliancesRowsCount(String search, List<Category> categories, List<PowerType> powerTypes, List<String> manufacturerNames) {
        Specification<Appliance> spec = createSpecification(search, categories, powerTypes, manufacturerNames);

        return repository.count(spec);
    }

    @Override
    public long getCountByManufacturerId(Long manufacturerId) {
        return repository.countByManufacturerId(manufacturerId);
    }

    private Specification<Appliance> createSpecification(String search, List<Category> categories, List<PowerType> powerTypes, List<String> manufacturerNames) {
        return Specification
                .where(ApplianceSpecification.containsSearch(search))
                .and(ApplianceSpecification.hasCategories(categories))
                .and(ApplianceSpecification.hasPowerTypes(powerTypes))
                .and(ApplianceSpecification.hasManufacturers(manufacturerNames));
    }

    private String saveImageToS3(MultipartFile image) {
        String contentType = image.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new ApplianceValidationException("Appliance image must have corresponding type");
        }

        try {
            return s3Service.uploadFile(image, "products");
        }
        catch (IOException e) {
            throw new ApplianceValidationException("Appliance image upload error! Try again");
        }
    }
}
