package com.commercex.commercex.catalog.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.commercex.commercex.catalog.model.ListingStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SellerProductResponse {

    private Long id;
    private Long productId;
    private String title;
    private String brand;
    private String upc;

    private String sku;
    private BigDecimal price;

    private Integer quantity;
    private ListingStatus status;

    private LocalDateTime createdAt;

}
