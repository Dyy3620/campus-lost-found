package com.campus.lostfound.service;

import com.campus.lostfound.dto.LoginForm;
import com.campus.lostfound.dto.RegisterForm;
import com.campus.lostfound.entity.User;

/**
 * 用户服务接口（注册、登录）。
 */
public interface UserService {

    User register(RegisterForm form);

    User login(LoginForm form);

    User getById(Long id);
}
