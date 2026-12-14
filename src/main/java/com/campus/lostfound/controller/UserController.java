package com.campus.lostfound.controller;

import com.campus.lostfound.common.SessionUtils;
import com.campus.lostfound.dto.LoginForm;
import com.campus.lostfound.dto.RegisterForm;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.exception.BizException;
import com.campus.lostfound.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 登录 / 注册 / 退出。登录状态保存在 Session 中，由登录拦截器统一校验。
 */
@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String redirect,
                            Model model,
                            HttpSession session) {
        if (SessionUtils.currentUser(session) != null) {
            return "redirect:/";
        }
        model.addAttribute("loginForm", new LoginForm());
        model.addAttribute("redirect", redirect == null ? "" : redirect);
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginForm") LoginForm loginForm,
                        BindingResult binding,
                        @RequestParam(required = false) String redirect,
                        HttpSession session,
                        Model model,
                        RedirectAttributes ra) {
        if (binding.hasErrors()) {
            model.addAttribute("redirect", redirect == null ? "" : redirect);
            return "auth/login";
        }
        User user;
        try {
            user = userService.login(loginForm);
        } catch (BizException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("redirect", redirect == null ? "" : redirect);
            return "auth/login";
        }
        session.setAttribute(SessionUtils.SESSION_USER, user);
        ra.addFlashAttribute("msg", "欢迎回来，" + user.getRealName());
        if (redirect != null && redirect.startsWith("/") && !redirect.startsWith("//")) {
            return "redirect:" + redirect;
        }
        return "redirect:/";
    }

    @GetMapping("/register")
    public String registerPage(Model model, HttpSession session) {
        if (SessionUtils.currentUser(session) != null) {
            return "redirect:/";
        }
        model.addAttribute("registerForm", new RegisterForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterForm form,
                           BindingResult binding,
                           HttpSession session,
                           Model model,
                           RedirectAttributes ra) {
        if (binding.hasErrors()) {
            return "auth/register";
        }
        User user;
        try {
            user = userService.register(form);
        } catch (BizException ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/register";
        }
        // 注册成功后直接登录
        session.setAttribute(SessionUtils.SESSION_USER, user);
        ra.addFlashAttribute("msg", "注册成功，欢迎加入校园失物招领平台");
        return "redirect:/";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes ra) {
        session.invalidate();
        ra.addFlashAttribute("msg", "你已安全退出登录");
        return "redirect:/login";
    }
}
