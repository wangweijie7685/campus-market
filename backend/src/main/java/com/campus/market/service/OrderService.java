package com.campus.market.service;

import com.campus.market.entity.Item;
import com.campus.market.entity.Order;
import com.campus.market.exception.BusinessException;
import com.campus.market.repository.ItemRepository;
import com.campus.market.repository.OrderRepository;
import com.campus.market.security.AuthContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository repo;
    private final ItemRepository itemRepo;
    private final AuthContext auth;
    public OrderService(OrderRepository repo, ItemRepository itemRepo, AuthContext auth) {
        this.repo = repo; this.itemRepo = itemRepo; this.auth = auth;
    }

    @Transactional
    public Order create(Long itemId) {
        Item item = itemRepo.findById(itemId).orElseThrow(() -> new BusinessException("商品不存在"));
        if (item.getSellerId().equals(auth.userId())) throw new BusinessException("不能预约自己发布的商品");
        if (!"ON_SALE".equals(item.getStatus())) throw new BusinessException("该商品当前不可预约");
        Order o = new Order();
        o.setItemId(item.getId());
        o.setItemTitle(item.getTitle());
        o.setBuyerId(auth.userId());
        o.setBuyerName(auth.username());
        o.setSellerId(item.getSellerId());
        o.setPrice(item.getPrice());
        o.setStatus("PENDING");
        return repo.save(o);
    }

    @Transactional
    public Order changeStatus(Long id, String status) {
        Order o = repo.findById(id).orElseThrow(() -> new BusinessException("订单不存在"));
        o.setStatus(status);
        return repo.save(o);
    }

    public List<Order> myOrders() { return repo.findByBuyerIdOrderByCreateTimeDesc(auth.userId()); }
    public List<Order> receivedOrders() { return repo.findBySellerIdOrderByCreateTimeDesc(auth.userId()); }
    public List<Order> all() { return repo.findAll(); }
}
