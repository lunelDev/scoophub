package com.scoophub.backend.domain.product;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByStatusOrderByCreatedAtDesc(ProductStatus status);

    List<Product> findAllByCreatedByOrderByCreatedAtDesc(Long createdBy);

    List<Product> findAllByOrderByCreatedAtDesc();
}
