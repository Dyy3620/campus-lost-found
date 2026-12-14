package com.campus.lostfound.interceptor;

import com.campus.lostfound.common.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 登录拦截器：发布、修改、删除、我的页面、认领操作都要求先登录。
 *
 * <p>列表页与详情页对游客开放，保证未登录也能浏览失物招领信息。</p>
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        // 静态资源等非 Controller 请求直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        HttpSession session = request.getSession(false);
        if (SessionUtils.currentUser(session) != null) {
            return true;
        }
        String uri = request.getRequestURI();
        // 列表页与详情页允许匿名访问，方便游客先浏览再登录
        if ("GET".equalsIgnoreCase(request.getMethod())
                && ("/items".equals(uri) || uri.matches("^/items/\\d+$"))) {
            return true;
        }
        String query = request.getQueryString();
        String target = query == null || query.isBlank() ? uri : uri + "?" + query;
        response.sendRedirect(request.getContextPath() + "/login?redirect="
                + URLEncoder.encode(target, StandardCharsets.UTF_8));
        return false;
    }
}
