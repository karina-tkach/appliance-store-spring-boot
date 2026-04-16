package com.appliances.appliance.service;

import com.appliances.appliance.model.Appliance;
import com.appliances.appliance.model.Category;
import com.appliances.appliance.model.PowerType;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;


public class ApplianceSpecification {
    private ApplianceSpecification() {}
    public static Specification<Appliance> hasCategories(List<Category> categories) {
        return (root, query, criteriaBuilder) -> {
            if (categories == null || categories.isEmpty()) {
                return criteriaBuilder.conjunction(); // no filtering
            }
            return root.get("category").in(categories);
        };
    }

    public static Specification<Appliance> hasPowerTypes(List<PowerType> powerTypes) {
        return (root, query, criteriaBuilder) -> {
            if (powerTypes == null || powerTypes.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return root.get("powerType").in(powerTypes);
        };
    }

    public static Specification<Appliance> hasManufacturers(List<String> manufacturerNames) {
        return (root, query, criteriaBuilder) -> {
            if (manufacturerNames == null || manufacturerNames.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return root.get("manufacturer").get("name").in(manufacturerNames);
        };
    }

    public static Specification<Appliance> containsSearch(String search) {
        return (root, query, criteriaBuilder) -> {
            if (search == null || search.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            String pattern = "%" + search.toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("modelCode")), pattern)
            );
        };
    }
}

