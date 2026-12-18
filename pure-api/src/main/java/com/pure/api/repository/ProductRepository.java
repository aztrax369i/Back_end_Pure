package com.pure.api.repository;

import com.pure.api.model.ProductModel;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ProductRepository extends JpaRepository<ProductModel, Long> {

    // Variantes activas con sus catalogos en una sola consulta
    @EntityGraph(attributePaths = {"gender", "category", "garmentType", "material", "color", "size"})
    List<ProductModel> findByActiveTrueOrderByIdAsc();

    // Filas activas e inactivas de un genero y prenda, para ubicar un modelo por nombre
    @EntityGraph(attributePaths = {"gender", "category", "garmentType", "material", "color", "size"})
    List<ProductModel> findByGenderIdAndGarmentTypeIdOrderByIdAsc(Long genderId, Long garmentTypeId);

    @EntityGraph(attributePaths = {"gender", "category", "garmentType", "material", "color", "size"})
    List<ProductModel> findByIdIn(Collection<Long> ids);

    boolean existsBySku(String sku);

    boolean existsByGarmentTypeId(Long garmentTypeId);

    // Descuenta stock solo si alcanza, evita vender de mas con pedidos simultaneos
    @Modifying(flushAutomatically = true)
    @Query("update ProductModel p set p.stock = p.stock - :quantity where p.id = :id and p.active = true and p.stock >= :quantity")
    int decreaseStock(@Param("id") Long id, @Param("quantity") int quantity);

    @Modifying(flushAutomatically = true)
    @Query("update ProductModel p set p.stock = p.stock + :quantity where p.id = :id")
    int increaseStock(@Param("id") Long id, @Param("quantity") int quantity);
}
