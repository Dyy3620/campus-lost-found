package com.campus.lostfound.controller;

import com.campus.lostfound.common.SessionUtils;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.service.ClaimService;
import com.campus.lostfound.service.ItemService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * "我的"相关页面：我的发布 / 我的认领 / 收到的申请。
 */
@Controller
@RequestMapping("/my")
public class MyController {

    private static final int PAGE_SIZE = 8;

    private final ItemService itemService;
    private final ClaimService claimService;

    public MyController(ItemService itemService, ClaimService claimService) {
        this.itemService = itemService;
        this.claimService = claimService;
    }

    @GetMapping("/items")
    public String myItems(@RequestParam(defaultValue = "1") int page,
                          Model model,
                          HttpSession session) {
        User me = SessionUtils.requireUser(session);
        model.addAttribute("page", itemService.findByPublisher(me.getId(), page, PAGE_SIZE));
        return "my/items";
    }

    @GetMapping("/claims")
    public String myClaims(@RequestParam(defaultValue = "1") int page,
                           Model model,
                           HttpSession session) {
        User me = SessionUtils.requireUser(session);
        model.addAttribute("page", claimService.listByApplicant(me.getId(), page, PAGE_SIZE));
        return "my/claims";
    }

    @GetMapping("/received")
    public String received(@RequestParam(defaultValue = "1") int page,
                           Model model,
                           HttpSession session) {
        User me = SessionUtils.requireUser(session);
        model.addAttribute("page", claimService.listReceived(me.getId(), page, PAGE_SIZE));
        return "my/received";
    }
}
