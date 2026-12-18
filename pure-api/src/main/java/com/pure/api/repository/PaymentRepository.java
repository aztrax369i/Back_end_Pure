package com.pure.api.repository;

import com.pure.api.model.PaymentModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<PaymentModel, Long> {

    // Pagos de varios pedidos, del mas reciente al mas antiguo
    @Query("select p from PaymentModel p where p.order.id in :orderIds order by p.id desc")
    List<PaymentModel> findByOrderIds(@Param("orderIds") Collection<Long> orderIds);

    Optional<PaymentModel> findFirstByOrderIdOrderByIdDesc(Long orderId);
}
