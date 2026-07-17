package com.commercex.commercex.order.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.commercex.commercex.order.model.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order,Long>{

    List<Order> findByCustomerId(Long customerId);
}
