package com.pure.api.repository;

import com.pure.api.model.GenderModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GenderRepository extends JpaRepository<GenderModel, Long> {

    Optional<GenderModel> findByNameIgnoreCase(String name);
}
