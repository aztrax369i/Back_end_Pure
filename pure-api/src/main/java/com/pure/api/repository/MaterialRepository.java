package com.pure.api.repository;

import com.pure.api.model.MaterialModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MaterialRepository extends JpaRepository<MaterialModel, Long> {

    Optional<MaterialModel> findByNameIgnoreCase(String name);
}
