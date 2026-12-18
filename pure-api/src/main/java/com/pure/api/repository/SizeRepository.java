package com.pure.api.repository;

import com.pure.api.model.SizeModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SizeRepository extends JpaRepository<SizeModel, Long> {

    Optional<SizeModel> findByNameIgnoreCase(String name);
}
