package com.campus.market.controller;
import com.campus.market.dto.ApiResponse;
import com.campus.market.entity.User;
import com.campus.market.repository.UserRepository;
import com.campus.market.security.AuthContext;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserRepository userRepo;
    private final AuthContext auth;
    public AdminController(UserRepository userRepo, AuthContext auth) { this.userRepo = userRepo; this.auth = auth; }
    @GetMapping("/users")
    public ApiResponse<?> users() {
        if (!auth.isAdmin()) return ApiResponse.fail("需要管理员权限");
        List<User> users = userRepo.findAll();
        return ApiResponse.ok(users.stream().map(u -> Map.of(
                "id", u.getId(), "username", u.getUsername(), "nickname", u.getNickname(),
                "role", u.getRole(), "status", u.getStatus())));
    }
}
