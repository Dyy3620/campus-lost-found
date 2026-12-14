package com.campus.lostfound.common;

import com.campus.lostfound.entity.User;
import com.campus.lostfound.exception.BizException;
import jakarta.servlet.http.HttpSession;

/**
 * 会话工具类：统一读写登录用户。
 */
public final class SessionUtils {

    /** 登录用户存放在 session 中的 key */
    public static final String SESSION_USER = "loginUser";

    private SessionUtils() {
    }

    /** 获取当前登录用户，未登录返回 null */
    public static User currentUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(SESSION_USER);
        return value instanceof User user ? user : null;
    }

    /** 获取当前登录用户，未登录抛出业务异常 */
    public static User requireUser(HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            throw new BizException("请先登录后再操作");
        }
        return user;
    }
}
