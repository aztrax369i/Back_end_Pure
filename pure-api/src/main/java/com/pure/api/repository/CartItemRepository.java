package com.pure.api.repository;

import com.pure.api.model.CartItemModel;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItemModel, Long> {

    @EntityGraph(attributePaths = {"product", "product.gender", "product.category", "product.garmentType",
            "product.material", "product.color", "product.size"})
    List<CartItemModel> findByUserIdOrderByIdAsc(Long userId);

    @Modifying(flushAutomatically = true)
    @Query("delete from CartItemModel c where c.user.id = :userId")
    int deleteByUser(@Param("userId") Long userId);

    // Quita variantes eliminadas o desactivadas de todos los carritos
    @Modifying(flushAutomatically = true)
    @Query("delete from CartItemModel c where c.product.id in :productIds")
    int deleteByProducts(@Param("productIds") Collection<Long> productIds);
}
