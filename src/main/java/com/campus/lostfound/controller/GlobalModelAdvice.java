package com.campus.lostfound.controller;

import com.campus.lostfound.common.SessionUtils;
import com.campus.lostfound.entity.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * 全局模型增强：所有页面都能直接使用 ${loginUser} 渲染导航栏登录状态。
 */
@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute("loginUser")
    public User loginUser(HttpSession session) {
        return SessionUtils.currentUser(session);
    }
}
