package com.campus.market.controller;

import com.campus.market.annotation.OpLog;
import com.campus.market.dto.ApiResponse;
import com.campus.market.security.AuthContext;
import com.campus.market.service.OrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;
    private final AuthContext auth;
    public OrderController(OrderService service, AuthContext auth) { this.service = service; this.auth = auth; }

    @PostMapping
    @OpLog(module = "订单", action = "预约商品")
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
    @OpLog(module = "订单", action = "变更订单状态")
    public ApiResponse<?> status(@PathVariable Long id, @RequestParam String status) {
        return ApiResponse.ok(service.changeStatus(id, status));
    }
}
