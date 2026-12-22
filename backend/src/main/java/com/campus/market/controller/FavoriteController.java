package com.campus.market.controller;

import com.campus.market.dto.ApiResponse;
import com.campus.market.service.FavoriteService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    private final FavoriteService service;
    public FavoriteController(FavoriteService service) { this.service = service; }

    /** 收藏/取消收藏（开关式：没收藏→收藏，已收藏→取消） */
    @PostMapping("/{itemId}")
    public ApiResponse<?> toggle(@PathVariable Long itemId) { return ApiResponse.ok(service.toggle(itemId)); }

    /** 当前用户收藏的商品 ID 列表 */
    @GetMapping("/ids")
    public ApiResponse<?> ids() { return ApiResponse.ok(service.myIds()); }

    /** 当前用户收藏的商品列表 */
    @GetMapping("/mine")
    public ApiResponse<?> mine() { return ApiResponse.ok(service.myItems()); }
}
