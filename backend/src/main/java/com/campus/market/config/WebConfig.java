package com.campus.market.config;

import com.campus.market.security.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.util.Map;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final JwtUtil jwtUtil;
    public WebConfig(JwtUtil jwtUtil) { this.jwtUtil = jwtUtil; }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(false)
                .maxAge(3600);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) throws Exception {
                String path = req.getRequestURI();
                if (path.startsWith("/api/auth/") || path.startsWith("/api/categories") || path.equals("/api/items") && req.getMethod().equals("GET")) {
                    // public endpoints; still try to parse token if present so logged-in users get identity
                }
                String header = req.getHeader("Authorization");
                if (header != null && header.startsWith("Bearer ")) {
                    try {
                        Claims c = jwtUtil.parse(header.substring(7));
                        req.setAttribute("username", c.getSubject());
                        req.setAttribute("role", c.get("role", String.class));
                        req.setAttribute("userId", c.get("userId", Long.class));
                    } catch (Exception ignored) { }
                }
                boolean isPublicGet = req.getMethod().equals("GET")
                        && (path.startsWith("/api/items") || path.startsWith("/api/categories")
                            || path.startsWith("/api/orders/all"));
                boolean needsAuth = path.startsWith("/api/") && !path.startsWith("/api/auth/") && !isPublicGet;
                if (needsAuth && req.getAttribute("userId") == null) {
                    resp.setStatus(401);
                    resp.setContentType("application/json;charset=UTF-8");
                    resp.getWriter().write("{\"code\":1,\"message\":\"未登录或令牌已过期\",\"data\":null}");
                    return false;
                }
                return true;
            }
        }).addPathPatterns("/api/**");
    }
}
