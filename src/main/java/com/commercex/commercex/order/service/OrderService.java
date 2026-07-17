package com.commercex.commercex.order.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.commercex.commercex.catalog.model.SellerProduct;
import com.commercex.commercex.catalog.repository.SellerProductRepository;
import com.commercex.commercex.order.dto.OrderResponse;
import com.commercex.commercex.order.dto.PlaceOrderRequest;
import com.commercex.commercex.order.dto.PlaceOrderRequest.OrderItemRequest;
import com.commercex.commercex.order.model.Order;
import com.commercex.commercex.order.model.OrderItem;
import com.commercex.commercex.order.model.OrderStatus;
import com.commercex.commercex.order.repository.OrderRepository;
import com.commercex.commercex.user.model.User;
import com.commercex.commercex.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final SellerProductRepository sellerProductRepository;
    private final UserRepository userRepository;

    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        User customer = userRepository.findById(request.getCustomerId())
                .orElseThrow(
                        () -> new IllegalArgumentException("Customer not found with ID: " + request.getCustomerId()));
        Order order = Order.builder()
                .customer(customer)
                .status(OrderStatus.PENDING)
                .totalPrice(BigDecimal.ZERO)
                .build();
        BigDecimal runningTotal = BigDecimal.ZERO;

        for (PlaceOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            SellerProduct sellerProduct = sellerProductRepository.findById(itemRequest.getSellerProductId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Product listing not found: " + itemRequest.getSellerProductId()));

            if (sellerProduct.getQuantity() < itemRequest.getQuantity()) {
                throw new IllegalArgumentException(String.format(
                        "Insufficient stock for product '%s'. Requested: %d, Available: %d",
                        sellerProduct.getProduct().getTitle(),
                        itemRequest.getQuantity(),
                        sellerProduct.getQuantity()));
            }

            sellerProduct.setQuantity(sellerProduct.getQuantity() - itemRequest.getQuantity());
            sellerProductRepository.save(sellerProduct);

            OrderItem orderItem = OrderItem.builder()
                    .sellerProduct(sellerProduct)
                    .quantity(itemRequest.getQuantity())
                    .price(sellerProduct.getPrice())
                    .productTitle(sellerProduct.getProduct().getTitle())
                    .productBrand(sellerProduct.getProduct().getBrand())
                    .build();

            order.addItem(orderItem);

            BigDecimal itemTotal = sellerProduct.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            runningTotal = runningTotal.add(itemTotal);

        }
        order.setTotalPrice(runningTotal);

        Order savedOrder = orderRepository.save(order);

        return mapToResponse(savedOrder);
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderResponse.OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> OrderResponse.OrderItemResponse.builder()
                        .id(item.getId())
                        .sellerProductId(item.getSellerProduct().getId())
                        .productTitle(item.getProductTitle())
                        .productBrand(item.getProductBrand())
                        .price(item.getPrice())
                        .quantity(item.getQuantity())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .customerId(order.getCustomer().getId())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .items(itemResponses)
                .build();
    }

}
