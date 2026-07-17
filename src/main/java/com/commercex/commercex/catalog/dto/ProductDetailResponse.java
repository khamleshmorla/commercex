package com.commercex.commercex.catalog.dto;

import java.math.BigDecimal;
import java.util.List;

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
public class ProductDetailResponse {

    private Long id;
    private String title;
    private String brand;
    private String upc;
    private OfferDetail featuredOffer;
    private List<OfferDetail> otherOffers;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OfferDetail {
        private Long sellerProductId;
        private Long sellerId;
        private String sellerName;
        private String sku;
        private BigDecimal price;
        private Integer quantity;
    }
}
