package com.campus.market.security;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class AuthContext {
    public Long userId() {
        Object v = request().getAttribute("userId");
        return v == null ? null : ((Number) v).longValue();
    }
    public String username() { return (String) request().getAttribute("username"); }
    public String role() { return (String) request().getAttribute("role"); }
    public boolean isAdmin() { return "ADMIN".equals(role()); }
    private HttpServletRequest request() {
        return ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
    }
}
