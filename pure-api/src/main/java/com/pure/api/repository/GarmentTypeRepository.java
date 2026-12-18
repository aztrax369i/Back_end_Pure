package com.pure.api.repository;

import com.pure.api.model.GarmentTypeModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GarmentTypeRepository extends JpaRepository<GarmentTypeModel, Long> {

    Optional<GarmentTypeModel> findByNameIgnoreCase(String name);
}
