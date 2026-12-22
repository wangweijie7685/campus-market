package com.campus.market.controller;

import com.campus.market.annotation.OpLog;
import com.campus.market.dto.ApiResponse;
import com.campus.market.dto.ItemRequest;
import com.campus.market.entity.Item;
import com.campus.market.security.AuthContext;
import com.campus.market.service.CommentService;
import com.campus.market.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/items")
public class ItemController {
    private final ItemService service;
    private final CommentService commentService;
    private final AuthContext auth;

    public ItemController(ItemService service, CommentService commentService, AuthContext auth) {
        this.service = service;
        this.commentService = commentService;
        this.auth = auth;
    }

    /**
     * 商品列表：支持 关键字 / 分类 / 状态 / 卖家 / 价格区间 / 排序 / 分页 任意组合
     */
    @GetMapping
    public ApiResponse<?> list(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) Long categoryId,
                               @RequestParam(required = false) String status,
                               @RequestParam(required = false) Long sellerId,
                               @RequestParam(required = false) BigDecimal minPrice,
                               @RequestParam(required = false) BigDecimal maxPrice,
                               @RequestParam(defaultValue = "latest") String sort,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "8") int size) {
        Page<Item> p = service.search(keyword, categoryId, status, sellerId, minPrice, maxPrice, sort, page, size);
        return ApiResponse.ok(Map.of(
                "list", p.getContent(),
                "total", p.getTotalElements(),
                "page", p.getNumber(),
                "size", p.getSize(),
                "pages", p.getTotalPages()));
    }

    @GetMapping("/stats")
    public ApiResponse<?> stats() { return ApiResponse.ok(service.stats()); }

    /** 热门搜索词 Top 8 */
    @GetMapping("/hot-keywords")
    public ApiResponse<?> hotKeywords() { return ApiResponse.ok(service.hotKeywords()); }

    @GetMapping("/{id}")
    public ApiResponse<?> detail(@PathVariable Long id) { return ApiResponse.ok(service.detail(id)); }

    /** 商品留言列表（公开） */
    @GetMapping("/{id}/comments")
    public ApiResponse<?> comments(@PathVariable Long id) { return ApiResponse.ok(commentService.list(id)); }

    /** 发表留言（需登录） */
    @PostMapping("/{id}/comments")
    @OpLog(module = "互动", action = "发表留言")
    public ApiResponse<?> addComment(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(commentService.add(id, body == null ? null : body.get("content")));
    }

    @PostMapping
    @OpLog(module = "商品", action = "发布商品")
    public ApiResponse<?> create(@Valid @RequestBody ItemRequest req) { return ApiResponse.ok(service.create(req)); }

    @PutMapping("/{id}")
    @OpLog(module = "商品", action = "编辑商品")
    public ApiResponse<?> update(@PathVariable Long id, @Valid @RequestBody ItemRequest req) {
        return ApiResponse.ok(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    @OpLog(module = "商品", action = "删除商品")
    public ApiResponse<?> delete(@PathVariable Long id) { service.delete(id); return ApiResponse.ok(); }

    @PutMapping("/{id}/status")
    @OpLog(module = "商品", action = "审核商品")
    public ApiResponse<?> changeStatus(@PathVariable Long id, @RequestParam String status) {
        if (!auth.isAdmin()) return ApiResponse.fail("需要管理员权限");
        return ApiResponse.ok(service.changeStatus(id, status));
    }
}
