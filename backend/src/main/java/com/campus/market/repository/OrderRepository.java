package com.campus.market.repository;
import com.campus.market.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByBuyerIdOrderByCreateTimeDesc(Long buyerId);
    List<Order> findBySellerIdOrderByCreateTimeDesc(Long sellerId);
    long countByStatus(String status);
}
