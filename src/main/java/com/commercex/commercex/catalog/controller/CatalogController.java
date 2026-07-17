package com.commercex.commercex.catalog.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.commercex.commercex.catalog.dto.ListProductRequest;
import com.commercex.commercex.catalog.dto.SellerProductResponse;
import com.commercex.commercex.catalog.service.CatalogService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/sellers")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;

    @PostMapping("/{sellerId}/products")
    public ResponseEntity<SellerProductResponse> listProduct(@PathVariable Long sellerId,
            @Valid @RequestBody ListProductRequest request) {
        SellerProductResponse response = catalogService.listProduct(sellerId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
