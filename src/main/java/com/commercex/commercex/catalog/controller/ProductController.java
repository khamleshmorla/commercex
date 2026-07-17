package com.commercex.commercex.catalog.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.commercex.commercex.catalog.dto.ProductDetailResponse;
import com.commercex.commercex.catalog.dto.ProductListResponse;
import com.commercex.commercex.catalog.service.CatalogService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final CatalogService catalogService;

    @GetMapping("/{productId}")
    public ResponseEntity<ProductDetailResponse> getProductDetails(@PathVariable Long productId) {
        ProductDetailResponse response = catalogService.getProductDetails(productId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<ProductListResponse>> getAllProducts(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ProductListResponse> response = catalogService.getAllProducts(page, size);
        return ResponseEntity.ok(response);
    }

}
