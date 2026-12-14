package com.campus.market.controller;
import com.campus.market.dto.ApiResponse;
import com.campus.market.entity.Category;
import com.campus.market.repository.CategoryRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryRepository repo;
    public CategoryController(CategoryRepository repo) { this.repo = repo; }
    @GetMapping
    public ApiResponse<?> list() { return ApiResponse.ok(repo.findAllByOrderBySortNoAscIdAsc()); }
}
