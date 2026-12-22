package com.campus.market.config;

import com.campus.market.security.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final JwtUtil jwtUtil;
    @Value("${app.upload.dir:uploads/}")
    private String uploadDir;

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

    /** 静态资源映射：把本地上传目录暴露成 /uploads/**，前端 <img src="/uploads/xxx.png"> 可直接访问 */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Paths.get(uploadDir).toAbsolutePath().normalize().toUri().toString();
        if (!location.endsWith("/")) location += "/";
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) throws Exception {
                String path = req.getRequestURI();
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
