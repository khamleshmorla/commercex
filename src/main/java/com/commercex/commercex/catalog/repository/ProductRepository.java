package com.commercex.commercex.catalog.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.commercex.commercex.catalog.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product,Long>{

    Optional<Product> findByUpc(String upc);
}
