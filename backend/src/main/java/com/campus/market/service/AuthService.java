package com.campus.market.service;

import com.campus.market.dto.AuthRequest;
import com.campus.market.entity.User;
import com.campus.market.exception.BusinessException;
import com.campus.market.repository.UserRepository;
import com.campus.market.security.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {
    private final UserRepository userRepo;
    private final JwtUtil jwtUtil;
    public AuthService(UserRepository userRepo, JwtUtil jwtUtil) {
        this.userRepo = userRepo; this.jwtUtil = jwtUtil;
    }
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Transactional
    public Map<String, Object> register(AuthRequest req) {
        if (userRepo.existsByUsername(req.getUsername())) throw new BusinessException("该学号已被注册");
        User u = new User(req.getUsername(),
                req.getNickname() == null || req.getNickname().isBlank() ? req.getUsername() : req.getNickname(),
                encoder.encode(req.getPassword()));
        userRepo.save(u);
        return tokenMap(u);
    }

    public Map<String, Object> login(AuthRequest req) {
        User u = userRepo.findByUsername(req.getUsername()).orElseThrow(() -> new BusinessException("账号或密码错误"));
        if (!encoder.matches(req.getPassword(), u.getPassword())) throw new BusinessException("账号或密码错误");
        if (!"ACTIVE".equals(u.getStatus())) throw new BusinessException("账号已被禁用");
        return tokenMap(u);
    }

    private Map<String, Object> tokenMap(User u) {
        String token = jwtUtil.generate(u.getUsername(), u.getRole(), u.getId());
        Map<String, Object> m = new HashMap<>();
        m.put("token", token);
        m.put("userId", u.getId());
        m.put("username", u.getUsername());
        m.put("nickname", u.getNickname());
        m.put("role", u.getRole());
        return m;
    }
}
