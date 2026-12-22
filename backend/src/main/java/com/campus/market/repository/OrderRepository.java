package com.campus.market.repository;

import com.campus.market.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByBuyerIdOrderByCreateTimeDesc(Long buyerId);
    List<Order> findBySellerIdOrderByCreateTimeDesc(Long sellerId);
    long countByStatus(String status);
    boolean existsByBuyerIdAndItemIdAndStatusIn(Long buyerId, Long itemId, Collection<String> statuses);
}
