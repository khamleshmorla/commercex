package com.commercex.commercex.catalog.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/v1/sellers/products")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;

    @PostMapping
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<SellerProductResponse> listProduct( @Valid @RequestBody ListProductRequest request,
        Principal principal
    ) {
        String userEmail = principal.getName();
        SellerProductResponse response = catalogService.listProduct(userEmail, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
