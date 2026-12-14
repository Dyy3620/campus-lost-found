package com.campus.lostfound.service.impl;

import com.campus.lostfound.dto.LoginForm;
import com.campus.lostfound.dto.RegisterForm;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.exception.BizException;
import com.campus.lostfound.repository.UserRepository;
import com.campus.lostfound.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户服务实现。
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public User register(RegisterForm form) {
        if (!form.isPasswordConfirmed()) {
            throw new BizException("两次输入的密码不一致");
        }
        String username = form.getUsername().strip();
        if (userRepository.existsByUsername(username)) {
            throw new BizException("账号「" + username + "」已被注册，请更换");
        }
        User user = new User();
        user.setUsername(username);
        // 密码使用 BCrypt 散列后入库，数据库中不保存明文
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRealName(form.getRealName().strip());
        user.setPhone(form.getPhone().strip());
        user.setRole("USER");
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User login(LoginForm form) {
        User user = userRepository.findByUsername(form.getUsername().strip())
                .orElseThrow(() -> new BizException("账号或密码错误"));
        if (!passwordEncoder.matches(form.getPassword(), user.getPassword())) {
            throw new BizException("账号或密码错误");
        }
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BizException("用户不存在"));
    }
}
