package com.campus.market.service;

import com.campus.market.dto.ItemRequest;
import com.campus.market.entity.Category;
import com.campus.market.entity.Item;
import com.campus.market.exception.BusinessException;
import com.campus.market.repository.CategoryRepository;
import com.campus.market.repository.ItemRepository;
import com.campus.market.repository.OrderRepository;
import com.campus.market.security.AuthContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ItemService {
    private final ItemRepository repo;
    private final CategoryRepository categoryRepo;
    private final OrderRepository orderRepo;
    private final NotificationService notifications;
    private final AuthContext auth;

    /** 热门搜索词计数器（内存版：演示足够，真实项目应放 Redis） */
    private final Map<String, Integer> hotCounter = new ConcurrentHashMap<>();

    public ItemService(ItemRepository repo, CategoryRepository categoryRepo, OrderRepository orderRepo,
                       NotificationService notifications, AuthContext auth) {
        this.repo = repo; this.categoryRepo = categoryRepo; this.orderRepo = orderRepo;
        this.notifications = notifications; this.auth = auth;
        // 初始化几个默认热搜词，页面一打开就有东西可点
        hotCounter.put("Java", 15);
        hotCounter.put("教材", 12);
        hotCounter.put("自行车", 9);
        hotCounter.put("键盘", 7);
        hotCounter.put("台灯", 5);
        hotCounter.put("吉他", 4);
        hotCounter.put("iPad", 3);
        hotCounter.put("篮球", 3);
    }

    /**
     * 查询商品列表 —— 把 Controller 传来的原始参数整理干净再交给 Repository。
     *
     * 步骤：清空参数 → 页码保护 → 选排序规则 → 调"万能动态 SQL"。
     *
     * @param sort 排序方式：latest=最新发布（默认） / price_asc=价格从低到高 / price_desc=价格从高到低
     */
    public Page<Item> search(String keyword, Long categoryId, String status, Long sellerId,
                             BigDecimal minPrice, BigDecimal maxPrice, String sort,
                             int page, int size) {
        String kw = blankToNull(keyword);
        if (kw != null) hotCounter.merge(kw, 1, Integer::sum);   // 记一次搜索热度

        String st = blankToNull(status);
        int safePage = Math.max(page, 0);
        int safeSize = Math.max(size, 1);

        Sort order = switch (sort == null ? "" : sort) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            default -> Sort.by(Sort.Direction.DESC, "createTime")
                    .and(Sort.by(Sort.Direction.DESC, "id"));
        };
        PageRequest pageable = PageRequest.of(safePage, safeSize, order);

        // 价格区间保护：传反了（最低价 > 最高价）就当没传
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            BigDecimal t = minPrice; minPrice = maxPrice; maxPrice = t;
        }
        return repo.search(kw, categoryId, st, sellerId, minPrice, maxPrice, pageable);
    }

    /** 热门搜索词 Top 8 */
    public List<Map<String, Object>> hotKeywords() {
        return hotCounter.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(8)
                .map(e -> Map.<String, Object>of("keyword", e.getKey(), "count", e.getValue()))
                .toList();
    }

    public Item detail(Long id) {
        return repo.findById(id).orElseThrow(() -> new BusinessException("商品不存在"));
    }

    @Transactional
    public Item create(ItemRequest req) {
        Item i = new Item();
        apply(i, req);
        i.setSellerId(auth.userId());
        i.setSellerName(auth.username());
        String st = req.getStatus() == null || req.getStatus().isBlank() ? "ON_SALE" : req.getStatus();
        i.setStatus(st);
        return repo.save(i);
    }

    @Transactional
    public Item update(Long id, ItemRequest req) {
        Item i = detail(id);
        if (!i.getSellerId().equals(auth.userId()) && !auth.isAdmin()) throw new BusinessException("只能编辑自己发布的商品");
        apply(i, req);
        if (req.getStatus() != null && !req.getStatus().isBlank()) i.setStatus(req.getStatus());
        i.setUpdateTime(LocalDateTime.now());
        return repo.save(i);
    }

    @Transactional
    public void delete(Long id) {
        Item i = detail(id);
        if (!i.getSellerId().equals(auth.userId()) && !auth.isAdmin()) throw new BusinessException("只能删除自己发布的商品");
        repo.delete(i);
    }

    @Transactional
    public Item changeStatus(Long id, String status) {
        Item i = detail(id);
        i.setStatus(status);
        i.setUpdateTime(LocalDateTime.now());
        repo.save(i);
        // 审核结果通知卖家
        if ("ON_SALE".equals(status) || "OFF_SHELF".equals(status)) {
            String result = "ON_SALE".equals(status) ? "已通过审核并上架" : "被驳回下架";
            notifications.send(i.getSellerId(), "AUDIT", "商品审核结果",
                    "您发布的「" + i.getTitle() + "」" + result + "。");
        }
        return i;
    }

    public Map<String, Object> stats() {
        Map<String, Object> m = new HashMap<>();
        m.put("onSale", repo.countByStatus("ON_SALE"));
        m.put("mine", auth.userId() == null ? 0 : repo.countBySellerId(auth.userId()));
        m.put("pending", repo.countByStatus("PENDING"));
        m.put("deals", orderRepo.countByStatus("DONE"));
        return m;
    }

    private void apply(Item i, ItemRequest req) {
        if (req.getTitle() == null || req.getTitle().isBlank()) throw new BusinessException("商品标题不能为空");
        if (req.getPrice() == null || req.getPrice().compareTo(BigDecimal.ZERO) < 0) throw new BusinessException("价格不合法");
        i.setTitle(req.getTitle());
        i.setDescription(req.getDescription());
        i.setPrice(req.getPrice());
        i.setCondition(req.getCondition());
        i.setImageUrl(req.getImageUrl());
        if (req.getCategoryId() != null) {
            Category c = categoryRepo.findById(req.getCategoryId()).orElseThrow(() -> new BusinessException("分类不存在"));
            i.setCategoryId(c.getId());
            i.setCategoryName(c.getName());
        }
    }
    private String blankToNull(String s) { return s == null || s.isBlank() ? null : s; }
}
