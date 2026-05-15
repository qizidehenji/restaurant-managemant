package com.work.restaurant.interceptor;

import com.work.restaurant.common.UserContext;
import com.work.restaurant.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import java.util.List;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();

        // 放行 OPTIONS 预检请求（解决前端跨域 403）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 白名单放行
        if (isOpenApi(uri)) {
            return true;
        }

        // ==================== 兼容前端 Authorization: Bearer token ====================
        String token = request.getHeader("token");
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }

        if (token == null || token.isBlank()) {
            return responseWrite(response, 401, "请先登录");
        }

        Claims claims;
        try {
            claims = jwtUtil.parseToken(token);
        } catch (Exception e) {
            return responseWrite(response, 401, "登录已过期");
        }

        // 解析 userId
        Object userIdObj = claims.get("userId");
        Long userId;
        if (userIdObj instanceof Integer) {
            userId = ((Integer) userIdObj).longValue();
        } else {
            userId = (Long) userIdObj;
        }

        // 解析角色
        String role = null;
        Object rolesObj = claims.get("roles");
        List<String> roles = null;

        if (rolesObj instanceof List<?>) {
            roles = (List<String>) rolesObj;
            if (!roles.isEmpty()) {
                role = roles.get(0);
            }
        }

        // 存入上下文
        UserContext.setUserId(userId);
        UserContext.setRole(role);

        // 权限校验
        if (roles == null || roles.isEmpty()) {
            return responseWrite(response, 403, "无角色权限");
        }

        boolean allow = false;
        for (String r : roles) {
            if (hasPermission(r, uri)) {
                allow = true;
                break;
            }
        }

        if (!allow) {
            return responseWrite(response, 403, "权限不足");
        }

        request.setAttribute("userId", userId);
        request.setAttribute("roles", roles);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        UserContext.clear();
    }

    private boolean isOpenApi(String uri) {
        return uri.equals("/member/login")
                || uri.equals("/login")
                || uri.equals("/register")
                || uri.equals("/admin/password/upgrade-all")
                || uri.equals("/member/register/customer");
    }

    private boolean hasPermission(String role, String uri) {
        if ("ADMIN".equals(role)) {
            return true;
        }
        if ("CASHIER".equals(role)) {
            return uri.startsWith("/member/query")
                    || uri.startsWith("/member/updatePoints")
                    || uri.startsWith("/order/")
                    || uri.startsWith("/business/status")
                    || uri.startsWith("/table/")
                    || uri.startsWith("/dish/list")
                    || uri.startsWith("/orderitem/list")
                    || uri.startsWith("/member/myInfo")
                    || uri.startsWith("/memberwallet/recharge")
                    || uri.startsWith("/memberwallet/batchRecharge")
                    || uri.startsWith("/member/pay")
                    || uri.startsWith("/member/leave/customer")
                    || uri.startsWith("/leave/customer")
                    || uri.startsWith("/memberwallet/wallet")
                    || uri.startsWith("/member/listCustomer")
                    || uri.startsWith("/member/listStaff");
        }
        if ("WAITER".equals(role)) {
            return uri.startsWith("/business/status")
                    || uri.startsWith("/order/reminders")
                    || uri.startsWith("/order/remind")
                    || uri.startsWith("/order/clearRemind")
                    || uri.startsWith("/table/")
                    || uri.startsWith("/order/create")
                    || uri.startsWith("/order/list")
                    || uri.startsWith("/orderitem/list")
                    || uri.startsWith("/order/pay")
                    || uri.startsWith("/dish/list")
                    || uri.startsWith("/order/my")
                    || uri.startsWith("/member/myInfo")
                    || uri.startsWith("/memberwallet/wallet");
        }
        if ("KITCHEN".equals(role)) {
            return uri.startsWith("/business/status")
                    || uri.startsWith("/order/reminders")
                    || uri.startsWith("/order/clearRemind")
                    || uri.startsWith("/order/kitchen")
                    || uri.startsWith("/dish/list")
                    || uri.startsWith("/order/my")
                    || uri.startsWith("/order/list")
                    || uri.startsWith("/order/updateStatus")
                    || uri.startsWith("/orderitem/list")
                    || uri.startsWith("/member/myInfo")
                    || uri.startsWith("/memberwallet/wallet");
        }
        if ("CUSTOMER".equals(role)) {
            return uri.startsWith("/business/status")
                    || uri.startsWith("/order/remind")
                    || uri.startsWith("/member/myInfo")
                    || uri.startsWith("/memberwallet/wallet")
                    || uri.startsWith("/memberwallet/recharge")
                    || uri.startsWith("/order/my")
                    || uri.startsWith("/order/create")
                    || uri.startsWith("/order/pay")
                    || uri.startsWith("/dish/list")
                    || uri.startsWith("/table/list")
                    || uri.startsWith("/orderitem/list")
                    || uri.startsWith("/leave/customer")
                    || uri.startsWith("/member/listCustomer");
        }
        return false;
    }

    private boolean responseWrite(HttpServletResponse response, int code, String msg) throws Exception {
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().write("{\"code\":" + code + ",\"msg\":\"" + msg + "\",\"data\":null}");
        return false;
    }
}
