package com.commercex.commercex.catalog.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.commercex.commercex.catalog.dto.ListProductRequest;
import com.commercex.commercex.catalog.dto.ProductDetailResponse;
import com.commercex.commercex.catalog.dto.SellerProductResponse;
import com.commercex.commercex.catalog.dto.ProductDetailResponse.OfferDetail;
import com.commercex.commercex.catalog.dto.ProductListResponse;
import com.commercex.commercex.catalog.model.ListingStatus;
import com.commercex.commercex.catalog.model.Product;
import com.commercex.commercex.catalog.model.SellerProduct;
import com.commercex.commercex.catalog.repository.ProductRepository;
import com.commercex.commercex.catalog.repository.SellerProductRepository;
import com.commercex.commercex.user.model.Seller;
import com.commercex.commercex.user.model.SellerStatus;
import com.commercex.commercex.user.repository.SellerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final ProductRepository productRepository;

    private final SellerProductRepository sellerProductRepository;

    private final SellerRepository sellerRepository;

    @Caching(evict ={
        @CacheEvict(value = "productList",allEntries = true),
        @CacheEvict(value = "productDetails",key="#result.productId")
    })
    @Transactional
    public SellerProductResponse listProduct(String userEmail, ListProductRequest request) {
        Seller seller = sellerRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Seller profile not found for user: " + userEmail));

        if (seller.getStatus() != SellerStatus.ACTIVE) {
            throw new IllegalArgumentException("Seller must be active to list products.");
        }
        if ((sellerProductRepository.findBySellerIdAndSku(seller.getId(), request.getSku()).isPresent())) {
            throw new IllegalArgumentException("SKU already exists: " + request.getSku());
        }

        Product product = productRepository.findByUpc(request.getUpc())
                .orElseGet(() -> {
                    Product newProduct = Product.builder()
                            .title(request.getTitle())
                            .brand(request.getBrand())
                            .upc(request.getUpc())
                            .build();
                    return productRepository.save(newProduct);
                });

        SellerProduct sellerProduct = SellerProduct
                .builder()
                .seller(seller)
                .product(product)
                .sku(request.getSku())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .status(ListingStatus.ACTIVE)
                .build();
        SellerProduct savedListing = sellerProductRepository.save(sellerProduct);

        return mapToResponse(savedListing);
    }

    private SellerProductResponse mapToResponse(SellerProduct sp) {

        return SellerProductResponse.builder()
                .id(sp.getId())
                .productId(sp.getProduct().getId())
                .title(sp.getProduct().getTitle())
                .brand((sp.getProduct().getBrand()))
                .upc(sp.getProduct().getUpc())
                .sku(sp.getSku())
                .price(sp.getPrice())
                .quantity(sp.getQuantity())
                .status(sp.getStatus())
                .createdAt(sp.getCreatedAt())
                .build();
    }

    @Cacheable(value = "productDetails" , key= "#productId")
    @Transactional(readOnly = true)
    public ProductDetailResponse getProductDetails(Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Priduct not found with ID: " + productId));

        List<SellerProduct> activeListings = sellerProductRepository.findByProductIdAndStatusOrderByPriceAsc(productId,
                ListingStatus.ACTIVE);

        OfferDetail featuredOffer = null;
        List<OfferDetail> otherOffers = new ArrayList<>();

        for (int i = 0; i < activeListings.size(); i++) {
            SellerProduct sp = activeListings.get(i);

            OfferDetail offer = OfferDetail.builder()
                    .sellerProductId(sp.getId())
                    .sellerId(sp.getSeller().getId())
                    .sellerName(sp.getSeller().getBusinessName())
                    .sku(sp.getSku())
                    .price(sp.getPrice())
                    .quantity(sp.getQuantity())
                    .build();
            if (i == 0) {
                featuredOffer = offer; // The first item is cheapest
            } else {
                otherOffers.add(offer);
            }

        }

        return ProductDetailResponse.builder()
                .id(product.getId())
                .title(product.getTitle())
                .brand(product.getBrand())
                .upc(product.getUpc())
                .featuredOffer(featuredOffer)
                .otherOffers(otherOffers)
                .build();

    }

    @Cacheable(value = "productList",key = "'page:' + #page + ':size:' + #size")
    @Transactional(readOnly = true)
    public Page<ProductListResponse> getAllProducts(int page, int size) {
        // Create page request (Note: Spring Data pages are 0-indexed!)
        Pageable pageable = PageRequest.of(page, size);

        // Find page of entities
        Page<Product> productPage = productRepository.findAll(pageable);

        // Map Page<Product> to Page<ProductListResponse> using the built-in .map()
        // method of Page
        return productPage.map(product -> ProductListResponse.builder()
                .id(product.getId())
                .title(product.getTitle())
                .brand(product.getBrand())
                .upc(product.getUpc())
                .build());
    }

}
