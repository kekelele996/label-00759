package com.shop.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class AuthInterceptor implements HandlerInterceptor {
    
    private static final Logger log = LoggerFactory.getLogger(AuthInterceptor.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    // 公开接口白名单（无需登录）
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
        "/user/login",
        "/user/register",
        "/product/page",
        "/product/",
        "/category/list",
        "/announcement/list",
        "/files/"
    );
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        String uri = request.getRequestURI();
        String method = request.getMethod();
        
        // 记录请求日志
        log.info("Request: {} {} from {}", method, uri, request.getRemoteAddr());
        
        // OPTIONS 请求直接放行（CORS预检）
        if ("OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }
        
        // 检查是否为公开接口
        if (isPublicPath(uri)) {
            return true;
        }
        
        // 从请求头获取用户ID进行简单认证
        String userId = request.getHeader("X-User-Id");
        String userRole = request.getHeader("X-User-Role");
        
        if (userId == null || userId.isEmpty()) {
            log.warn("Unauthorized access attempt to: {}", uri);
            sendUnauthorized(response, "请先登录");
            return false;
        }
        
        // 角色权限校验
        if (!checkRolePermission(uri, userRole)) {
            log.warn("Forbidden access: user {} with role {} to {}", userId, userRole, uri);
            sendForbidden(response, "无权限访问");
            return false;
        }
        
        // 将用户信息存入请求属性，供后续使用
        request.setAttribute("currentUserId", Long.parseLong(userId));
        request.setAttribute("currentUserRole", userRole);
        
        return true;
    }
    
    private boolean isPublicPath(String uri) {
        return PUBLIC_PATHS.stream().anyMatch(path -> uri.contains(path));
    }
    
    private boolean checkRolePermission(String uri, String role) {
        if (role == null) return false;
        
        // 管理员接口权限
        if (uri.startsWith("/user/page") || uri.startsWith("/user/delete") || 
            (uri.startsWith("/category") && !uri.equals("/category/list")) ||
            (uri.startsWith("/announcement") && !uri.equals("/announcement/list"))) {
            return "admin".equals(role);
        }
        
        // 商家接口权限
        if (uri.startsWith("/product/add") || uri.startsWith("/product/update") || 
            uri.startsWith("/product/delete") || uri.startsWith("/order/ship")) {
            return "merchant".equals(role) || "admin".equals(role);
        }
        
        return true;
    }
    
    private void sendUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(401, message)));
    }
    
    private void sendForbidden(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(403, message)));
    }
}
