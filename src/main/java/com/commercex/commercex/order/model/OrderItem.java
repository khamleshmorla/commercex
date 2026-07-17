package com.commercex.commercex.order.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

import com.commercex.commercex.catalog.model.SellerProduct;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Connects back to the parent order
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // Connects to the seller listing that was purchased
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_product_id", nullable = false)
    private SellerProduct sellerProduct;

    @Column(nullable = false)
    private Integer quantity;

    // IMMUTABLE SNAPSHOT DATA (Stored at the moment of order)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price; // The price paid per unit

    @Column(nullable = false)
    private String productTitle; // Copy of global product title

    @Column(nullable = false)
    private String productBrand; // Copy of global brand name
}
