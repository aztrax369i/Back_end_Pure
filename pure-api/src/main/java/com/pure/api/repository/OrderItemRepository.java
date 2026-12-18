package com.pure.api.repository;

import com.pure.api.model.OrderItemModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItemModel, Long> {

    // Variantes que ya aparecen en pedidos y no se pueden borrar fisicamente
    @Query("select distinct i.product.id from OrderItemModel i where i.product.id in :productIds")
    List<Long> findPurchasedProductIds(@Param("productIds") Collection<Long> productIds);
}
