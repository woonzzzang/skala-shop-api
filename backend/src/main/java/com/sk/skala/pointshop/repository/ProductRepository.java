package com.sk.skala.pointshop.repository;

import com.sk.skala.pointshop.data.table.Product;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByProductName(String productName);

    Page<Product> findByProductCategory(String productCategory, Pageable pageable);
}
