package com.appliances.manufacturer.repository;

import com.appliances.manufacturer.model.Manufacturer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ManufacturerRepository extends JpaRepository<Manufacturer, Long> {
    boolean existsByName(String name);

    Page<Manufacturer> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );
    long countByNameContainingIgnoreCase(String name);
}
