package com.pure.api.repository;

import com.pure.api.model.ColorModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ColorRepository extends JpaRepository<ColorModel, Long> {

    Optional<ColorModel> findByNameIgnoreCase(String name);
}
