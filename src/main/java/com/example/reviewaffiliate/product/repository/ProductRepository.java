package com.example.reviewaffiliate.product.repository;

import com.example.reviewaffiliate.product.domain.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @EntityGraph(attributePaths = "category")
    Optional<Product> findWithCategoryById(Long id);

    @Override
    @EntityGraph(attributePaths = "category")
    List<Product> findAll();
}
