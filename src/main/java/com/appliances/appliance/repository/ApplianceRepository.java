package com.appliances.appliance.repository;

import com.appliances.appliance.model.Appliance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ApplianceRepository extends JpaRepository<Appliance, Long>, JpaSpecificationExecutor<Appliance> {
    long countByManufacturerId(Long manufacturerId);
}
