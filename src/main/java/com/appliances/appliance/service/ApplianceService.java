package com.appliances.appliance.service;

import com.appliances.appliance.dto.ApplianceDto;
import com.appliances.appliance.model.Category;
import com.appliances.appliance.model.PowerType;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ApplianceService {
    ApplianceDto createAppliance(ApplianceDto dto, MultipartFile image);
    ApplianceDto updateApplianceById(Long id, ApplianceDto dto, MultipartFile image);
    void deleteApplianceById(Long id);
    ApplianceDto getApplianceById(Long id);
    List<ApplianceDto> getAllAppliances(int pageNumber, int pageSize, String search,
                                        List<Category> categories, List<PowerType> powerTypes, List<String> manufacturerNames, String sort);
    long getAppliancesRowsCount(String search, List<Category> categories, List<PowerType> powerTypes, List<String> manufacturerNames);
    long getCountByManufacturerId(Long manufacturerId);
}
