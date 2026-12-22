package com.campus.market.service;

import com.campus.market.entity.Item;
import com.campus.market.entity.Order;
import com.campus.market.repository.FavoriteRepository;
import com.campus.market.repository.ItemCommentRepository;
import com.campus.market.repository.ItemRepository;
import com.campus.market.repository.OrderRepository;
import com.campus.market.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理后台数据看板：一次性返回所有图表需要的数据。
 *   cards        — 顶部 8 个指标
 *   categoryStats— 分类商品分布（饼图）
 *   statusStats  — 商品状态分布（环形图）
 *   trend        — 近 7 天每日新增商品数 / 订单数（折线图）
 *   topSellers   — 发布商品最多的 5 位卖家（横向柱状图）
 *   priceStats   — 各价格区间商品数量（柱状图）
 */
@Service
public class DashboardService {
    private final UserRepository userRepo;
    private final ItemRepository itemRepo;
    private final OrderRepository orderRepo;
    private final FavoriteRepository favoriteRepo;
    private final ItemCommentRepository commentRepo;

    public DashboardService(UserRepository userRepo, ItemRepository itemRepo, OrderRepository orderRepo,
                            FavoriteRepository favoriteRepo, ItemCommentRepository commentRepo) {
        this.userRepo = userRepo; this.itemRepo = itemRepo; this.orderRepo = orderRepo;
        this.favoriteRepo = favoriteRepo; this.commentRepo = commentRepo;
    }

    public Map<String, Object> overview() {
        List<Item> allItems = itemRepo.findAll();
        List<Order> allOrders = orderRepo.findAll();

        // ---------- 顶部指标卡 ----------
        Map<String, Object> cards = new HashMap<>();
        cards.put("users", userRepo.count());
        cards.put("items", allItems.size());
        cards.put("orders", allOrders.size());
        cards.put("deals", orderRepo.countByStatus("DONE"));
        cards.put("onSale", itemRepo.countByStatus("ON_SALE"));
        cards.put("pending", itemRepo.countByStatus("PENDING"));
        cards.put("favorites", favoriteRepo.count());
        cards.put("comments", commentRepo.count());
        BigDecimal gmv = allOrders.stream()
                .filter(o -> "DONE".equals(o.getStatus()))
                .map(Order::getPrice).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        cards.put("gmv", gmv);

        // ---------- 分类分布（SQL group by） ----------
        List<Map<String, Object>> categoryStats = itemRepo.countGroupByCategory().stream()
                .map(r -> Map.<String, Object>of("name", String.valueOf(r[0]), "value", ((Number) r[1]).longValue()))
                .toList();

        // ---------- 状态分布（SQL group by，转中文） ----------
        Map<String, String> statusName = Map.of(
                "ON_SALE", "在售", "PENDING", "待审核", "SOLD", "已售出", "OFF_SHELF", "已下架");
        List<Map<String, Object>> statusStats = itemRepo.countGroupByStatus().stream()
                .map(r -> Map.<String, Object>of(
                        "name", statusName.getOrDefault(String.valueOf(r[0]), String.valueOf(r[0])),
                        "value", ((Number) r[1]).longValue()))
                .toList();

        // ---------- 近 7 天趋势 ----------
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(6);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
        List<String> dates = new ArrayList<>();
        for (int i = 0; i < 7; i++) dates.add(start.plusDays(i).format(fmt));
        long[] itemDaily = new long[7];
        long[] orderDaily = new long[7];
        for (Item it : allItems) {
            if (it.getCreateTime() == null) continue;
            long idx = ChronoUnit.DAYS.between(start, it.getCreateTime().toLocalDate());
            if (idx >= 0 && idx < 7) itemDaily[(int) idx]++;
        }
        for (Order o : allOrders) {
            if (o.getCreateTime() == null) continue;
            long idx = ChronoUnit.DAYS.between(start, o.getCreateTime().toLocalDate());
            if (idx >= 0 && idx < 7) orderDaily[(int) idx]++;
        }
        Map<String, Object> trend = new LinkedHashMap<>();
        trend.put("dates", dates);
        trend.put("items", itemDaily);
        trend.put("orders", orderDaily);

        // ---------- 卖家发布量 Top5 ----------
        Map<String, Long> sellerCount = allItems.stream()
                .filter(i -> i.getSellerName() != null)
                .collect(Collectors.groupingBy(Item::getSellerName, Collectors.counting()));
        List<Map<String, Object>> topSellers = sellerCount.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(5)
                .map(e -> Map.<String, Object>of("name", e.getKey(), "value", e.getValue()))
                .toList();

        // ---------- 价格区间分布 ----------
        String[] priceLabels = {"0-50", "50-100", "100-300", "300-800", "800+"};
        long[] priceBuckets = new long[5];
        for (Item it : allItems) {
            BigDecimal p = it.getPrice();
            if (p == null) continue;
            double v = p.doubleValue();
            if (v < 50) priceBuckets[0]++;
            else if (v < 100) priceBuckets[1]++;
            else if (v < 300) priceBuckets[2]++;
            else if (v < 800) priceBuckets[3]++;
            else priceBuckets[4]++;
        }
        List<Map<String, Object>> priceStats = new ArrayList<>();
        for (int i = 0; i < priceLabels.length; i++) {
            priceStats.add(Map.of("name", priceLabels[i], "value", priceBuckets[i]));
        }

        Map<String, Object> res = new HashMap<>();
        res.put("cards", cards);
        res.put("categoryStats", categoryStats);
        res.put("statusStats", statusStats);
        res.put("trend", trend);
        res.put("topSellers", topSellers);
        res.put("priceStats", priceStats);
        return res;
    }
}
