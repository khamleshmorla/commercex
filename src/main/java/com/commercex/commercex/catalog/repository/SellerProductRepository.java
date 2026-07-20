package com.commercex.commercex.catalog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.commercex.commercex.catalog.model.ListingStatus;
import com.commercex.commercex.catalog.model.SellerProduct;

@Repository
public interface SellerProductRepository extends JpaRepository<SellerProduct, Long> {

    Optional<SellerProduct> findBySku(String sku);

    Optional<SellerProduct> findBySellerIdAndSku(Long sellerId, String sku);

    List<SellerProduct> findBySellerId(Long sellerId);

    List<SellerProduct> findByProductIdAndStatusOrderByPriceAsc(Long productId, ListingStatus status);
}
