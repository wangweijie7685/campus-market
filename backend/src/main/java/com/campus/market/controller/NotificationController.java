package com.campus.market.controller;

import com.campus.market.dto.ApiResponse;
import com.campus.market.service.NotificationService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService service;
    public NotificationController(NotificationService service) { this.service = service; }

    @GetMapping
    public ApiResponse<?> list() { return ApiResponse.ok(service.myList()); }

    /** 顶栏铃铛红点用：未读数量 */
    @GetMapping("/unread-count")
    public ApiResponse<?> unreadCount() { return ApiResponse.ok(Map.of("count", service.unreadCount())); }

    @PutMapping("/{id}/read")
    public ApiResponse<?> read(@PathVariable Long id) { service.markRead(id); return ApiResponse.ok(); }

    @PutMapping("/read-all")
    public ApiResponse<?> readAll() { return ApiResponse.ok(Map.of("updated", service.markAllRead())); }
}
