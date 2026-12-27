package com.devSuperior.DSCommerci.repositories;

import com.devSuperior.DSCommerci.entities.Order;
import com.devSuperior.DSCommerci.entities.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
}
