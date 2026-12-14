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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class ItemService {
    private final ItemRepository repo;
    private final CategoryRepository categoryRepo;
    private final OrderRepository orderRepo;
    private final AuthContext auth;
    public ItemService(ItemRepository repo, CategoryRepository categoryRepo, OrderRepository orderRepo, AuthContext auth) {
        this.repo = repo; this.categoryRepo = categoryRepo; this.orderRepo = orderRepo; this.auth = auth;
    }

    public Page<Item> search(String keyword, Long categoryId, String status, Long sellerId, int page, int size) {
        return repo.search(blankToNull(keyword), categoryId, blankToNull(status), sellerId, PageRequest.of(Math.max(page,0), Math.max(size,1)));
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
        return repo.save(i);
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
