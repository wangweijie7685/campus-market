package com.campus.market.service;

import com.campus.market.entity.Item;
import com.campus.market.entity.Order;
import com.campus.market.exception.BusinessException;
import com.campus.market.repository.ItemRepository;
import com.campus.market.repository.OrderRepository;
import com.campus.market.security.AuthContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单/预约服务。
 * 业务流程：买家预约(PENDING) → 卖家家标记完成(DONE)/取消(CANCELLED)
 * 每个环节都会给"对方"推一条站内通知；订单完成时商品自动变为已售出(SOLD)。
 */
@Service
public class OrderService {
    private final OrderRepository repo;
    private final ItemRepository itemRepo;
    private final NotificationService notifications;
    private final AuthContext auth;

    public OrderService(OrderRepository repo, ItemRepository itemRepo,
                        NotificationService notifications, AuthContext auth) {
        this.repo = repo; this.itemRepo = itemRepo;
        this.notifications = notifications; this.auth = auth;
    }

    @Transactional
    public Order create(Long itemId) {
        Item item = itemRepo.findById(itemId).orElseThrow(() -> new BusinessException("商品不存在"));
        if (item.getSellerId().equals(auth.userId())) throw new BusinessException("不能预约自己发布的商品");
        if (!"ON_SALE".equals(item.getStatus())) throw new BusinessException("该商品当前不可预约");
        if (repo.existsByBuyerIdAndItemIdAndStatusIn(
                auth.userId(), itemId, List.of("PENDING", "DEALING"))) {
            throw new BusinessException("您已预约过该商品，请等待卖家确认");
        }
        Order o = new Order();
        o.setItemId(item.getId());
        o.setItemTitle(item.getTitle());
        o.setBuyerId(auth.userId());
        o.setBuyerName(auth.username());
        o.setSellerId(item.getSellerId());
        o.setPrice(item.getPrice());
        o.setStatus("PENDING");
        repo.save(o);

        notifications.send(item.getSellerId(), "ORDER", "新预约提醒",
                "您发布的「" + item.getTitle() + "」被 " + o.getBuyerName()
                        + " 预约，成交价 ¥" + item.getPrice() + "，请到个人中心处理。");
        return o;
    }

    @Transactional
    public Order changeStatus(Long id, String status) {
        Order o = repo.findById(id).orElseThrow(() -> new BusinessException("订单不存在"));
        Long uid = auth.userId();
        // 只有买家、卖家或管理员可以改状态
        if (!auth.isAdmin() && !uid.equals(o.getBuyerId()) && !uid.equals(o.getSellerId())) {
            throw new BusinessException("无权操作该订单");
        }
        o.setStatus(status);
        repo.save(o);

        // 订单成交 → 商品自动变为已售出
        if ("DONE".equals(status)) {
            itemRepo.findById(o.getItemId()).ifPresent(it -> {
                it.setStatus("SOLD");
                it.setUpdateTime(LocalDateTime.now());
                itemRepo.save(it);
            });
        }
        String label = switch (status) {
            case "PENDING" -> "待确认";
            case "DEALING" -> "交易中";
            case "DONE" -> "已成交";
            case "CANCELLED" -> "已取消";
            default -> status;
        };
        // 通知"对方"：买家操作就通知卖家，卖家操作就通知买家
        Long target = uid.equals(o.getBuyerId()) ? o.getSellerId() : o.getBuyerId();
        notifications.send(target, "ORDER", "订单状态更新",
                "商品「" + o.getItemTitle() + "」的预约状态已更新为：" + label);
        return o;
    }

    public List<Order> myOrders() { return repo.findByBuyerIdOrderByCreateTimeDesc(auth.userId()); }
    public List<Order> receivedOrders() { return repo.findBySellerIdOrderByCreateTimeDesc(auth.userId()); }
    public List<Order> all() { return repo.findAll(); }
}
