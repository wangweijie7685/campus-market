package com.campus.market.controller;

import com.campus.market.dto.ApiResponse;
import com.campus.market.dto.AuthRequest;
import com.campus.market.entity.User;
import com.campus.market.repository.UserRepository;
import com.campus.market.security.AuthContext;
import com.campus.market.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UserRepository userRepo;
    private final AuthContext auth;
    public AuthController(AuthService authService, UserRepository userRepo, AuthContext auth) {
        this.authService = authService; this.userRepo = userRepo; this.auth = auth;
    }

    @PostMapping("/register")
    public ApiResponse<?> register(@Valid @RequestBody AuthRequest req) {
        return ApiResponse.ok(authService.register(req));
    }

    @PostMapping("/login")
    public ApiResponse<?> login(@Valid @RequestBody AuthRequest req) {
        return ApiResponse.ok(authService.login(req));
    }

    @GetMapping("/me")
    public ApiResponse<?> me() {
        User u = userRepo.findById(auth.userId()).orElse(null);
        if (u == null) return ApiResponse.fail("未登录");
        Map<String, Object> m = new HashMap<>();
        m.put("userId", u.getId()); m.put("username", u.getUsername());
        m.put("nickname", u.getNickname()); m.put("role", u.getRole());
        return ApiResponse.ok(m);
    }
}
