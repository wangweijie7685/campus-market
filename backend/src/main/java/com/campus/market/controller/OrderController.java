package com.campus.market.controller;
import com.campus.market.dto.ApiResponse;
import com.campus.market.entity.Order;
import com.campus.market.security.AuthContext;
import com.campus.market.service.OrderService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;
    private final AuthContext auth;
    public OrderController(OrderService service, AuthContext auth) { this.service = service; this.auth = auth; }
    @PostMapping
    public ApiResponse<?> create(@RequestParam Long itemId) { return ApiResponse.ok(service.create(itemId)); }
    @GetMapping("/mine")
    public ApiResponse<?> mine() { return ApiResponse.ok(service.myOrders()); }
    @GetMapping("/received")
    public ApiResponse<?> received() { return ApiResponse.ok(service.receivedOrders()); }
    @GetMapping("/all")
    public ApiResponse<?> all() {
        if (!auth.isAdmin()) return ApiResponse.fail("需要管理员权限");
        return ApiResponse.ok(service.all());
    }
    @PutMapping("/{id}/status")
    public ApiResponse<?> status(@PathVariable Long id, @RequestParam String status) {
        return ApiResponse.ok(service.changeStatus(id, status));
    }
}
