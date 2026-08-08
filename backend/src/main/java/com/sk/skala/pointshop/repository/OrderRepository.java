package com.sk.skala.pointshop.repository;

import com.sk.skala.pointshop.data.table.PurchaseOrder;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<PurchaseOrder, Long> {

    List<PurchaseOrder> findByCustomer_CustomerIdOrderByOrderedAtDesc(String customerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from PurchaseOrder o where o.id = :orderId and o.customer.customerId = :customerId")
    Optional<PurchaseOrder> findLockedByIdAndCustomerId(
        @Param("orderId") Long orderId,
        @Param("customerId") String customerId
    );
}
