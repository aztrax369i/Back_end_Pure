package com.pure.api.repository;

import com.pure.api.model.OrderModel;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<OrderModel, Long> {

    @EntityGraph(attributePaths = {"user", "items", "items.product", "items.product.gender",
            "items.product.garmentType", "items.product.material", "items.product.color", "items.product.size"})
    List<OrderModel> findByUserIdOrderByIdDesc(Long userId);

    @EntityGraph(attributePaths = {"user", "items", "items.product", "items.product.gender",
            "items.product.garmentType", "items.product.material", "items.product.color", "items.product.size"})
    List<OrderModel> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"user", "items", "items.product", "items.product.gender",
            "items.product.garmentType", "items.product.material", "items.product.color", "items.product.size"})
    Optional<OrderModel> findWithItemsById(Long id);
}
