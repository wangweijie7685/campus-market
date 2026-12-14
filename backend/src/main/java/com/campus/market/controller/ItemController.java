package com.campus.market.controller;

import com.campus.market.dto.ApiResponse;
import com.campus.market.dto.ItemRequest;
import com.campus.market.entity.Item;
import com.campus.market.security.AuthContext;
import com.campus.market.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/items")
public class ItemController {
    private final ItemService service;
    private final AuthContext auth;
    public ItemController(ItemService service, AuthContext auth) { this.service = service; this.auth = auth; }

    @GetMapping
    public ApiResponse<?> list(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) Long categoryId,
                               @RequestParam(required = false) String status,
                               @RequestParam(required = false) Long sellerId,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "8") int size) {
        Page<Item> p = service.search(keyword, categoryId, status, sellerId, page, size);
        return ApiResponse.ok(Map.of(
                "list", p.getContent(),
                "total", p.getTotalElements(),
                "page", p.getNumber(),
                "size", p.getSize(),
                "pages", p.getTotalPages()));
    }

    @GetMapping("/stats")
    public ApiResponse<?> stats() { return ApiResponse.ok(service.stats()); }

    @GetMapping("/{id}")
    public ApiResponse<?> detail(@PathVariable Long id) { return ApiResponse.ok(service.detail(id)); }

    @PostMapping
    public ApiResponse<?> create(@Valid @RequestBody ItemRequest req) { return ApiResponse.ok(service.create(req)); }

    @PutMapping("/{id}")
    public ApiResponse<?> update(@PathVariable Long id, @Valid @RequestBody ItemRequest req) {
        return ApiResponse.ok(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Long id) { service.delete(id); return ApiResponse.ok(); }

    @PutMapping("/{id}/status")
    public ApiResponse<?> changeStatus(@PathVariable Long id, @RequestParam String status) {
        if (!auth.isAdmin()) return ApiResponse.fail("需要管理员权限");
        return ApiResponse.ok(service.changeStatus(id, status));
    }
}
