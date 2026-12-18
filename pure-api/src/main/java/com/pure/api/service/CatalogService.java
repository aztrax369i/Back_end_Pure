package com.pure.api.service;

import com.pure.api.dto.CatalogItemResponse;
import com.pure.api.dto.CatalogsResponse;
import com.pure.api.exception.ConflictException;
import com.pure.api.exception.ResourceNotFoundException;
import com.pure.api.model.GarmentTypeModel;
import com.pure.api.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogService {

    private static final Sort BY_ID = Sort.by("id");

    private final GenderRepository genderRepository;
    private final GarmentTypeRepository garmentTypeRepository;
    private final CategoryRepository categoryRepository;
    private final MaterialRepository materialRepository;
    private final ColorRepository colorRepository;
    private final SizeRepository sizeRepository;
    private final ProductRepository productRepository;

    public CatalogService(GenderRepository genderRepository, GarmentTypeRepository garmentTypeRepository,
                          CategoryRepository categoryRepository, MaterialRepository materialRepository,
                          ColorRepository colorRepository, SizeRepository sizeRepository,
                          ProductRepository productRepository) {
        this.genderRepository = genderRepository;
        this.garmentTypeRepository = garmentTypeRepository;
        this.categoryRepository = categoryRepository;
        this.materialRepository = materialRepository;
        this.colorRepository = colorRepository;
        this.sizeRepository = sizeRepository;
        this.productRepository = productRepository;
    }

    // Todos los catalogos en una sola respuesta
    @Transactional(readOnly = true)
    public CatalogsResponse findAll() {
        return new CatalogsResponse(
                genderRepository.findAll(BY_ID).stream().map(CatalogItemResponse::from).toList(),
                garmentTypeRepository.findAll(BY_ID).stream().map(CatalogItemResponse::from).toList(),
                categoryRepository.findAll(BY_ID).stream().map(CatalogItemResponse::from).toList(),
                materialRepository.findAll(BY_ID).stream().map(CatalogItemResponse::from).toList(),
                colorRepository.findAll(BY_ID).stream().map(CatalogItemResponse::from).toList(),
                sizeRepository.findAll(BY_ID).stream().map(CatalogItemResponse::from).toList()
        );
    }

    // Alta de un tipo de prenda desde el panel
    @Transactional
    public GarmentTypeModel createGarmentType(String name) {
        String value = name.strip();
        if (garmentTypeRepository.findByNameIgnoreCase(value).isPresent()) {
            throw new ConflictException("Esa prenda ya existe.", "name");
        }
        return garmentTypeRepository.save(new GarmentTypeModel(value));
    }

    // Solo se elimina si ningun producto la usa
    @Transactional
    public void deleteGarmentType(Long id) {
        GarmentTypeModel type = garmentTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("La prenda no existe."));
        if (productRepository.existsByGarmentTypeId(id)) {
            throw new ConflictException("No se puede eliminar: hay productos que usan esta prenda.");
        }
        garmentTypeRepository.delete(type);
    }
}
