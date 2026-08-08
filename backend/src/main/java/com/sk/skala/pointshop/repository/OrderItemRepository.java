package com.sk.skala.pointshop.repository;

import com.sk.skala.pointshop.data.table.Customer;
import com.sk.skala.pointshop.data.table.OrderItem;
import com.sk.skala.pointshop.data.table.PurchaseOrder;
import com.sk.skala.pointshop.data.table.Product;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByPurchaseOrder_Customer_CustomerId(String customerId);

    List<OrderItem> findByPurchaseOrderAndProduct(PurchaseOrder purchaseOrder, Product product);

    Optional<OrderItem> findFirstByPurchaseOrder_CustomerAndProductAndPurchaseOrder_StatusOrderByPurchaseOrder_OrderedAtDesc(
        Customer customer,
        Product product,
        String status
    );
}
