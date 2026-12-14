package com.campus.lostfound.controller;

import com.campus.lostfound.common.SessionUtils;
import com.campus.lostfound.dto.ClaimForm;
import com.campus.lostfound.service.ClaimService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 认领申请控制器：提交申请、发布者处理申请。
 */
@Controller
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    /** 提交认领申请 */
    @PostMapping("/items/{id}/claims")
    public String apply(@PathVariable Long id,
                        @Valid @ModelAttribute("claimForm") ClaimForm claimForm,
                        BindingResult binding,
                        HttpSession session,
                        RedirectAttributes ra) {
        if (binding.hasErrors()) {
            ra.addFlashAttribute("error", binding.getAllErrors().isEmpty()
                    ? "请填写认领说明" : binding.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/items/" + id;
        }
        claimService.apply(id, claimForm, SessionUtils.requireUser(session));
        ra.addFlashAttribute("msg", "认领申请已提交，请等待发布者处理");
        return "redirect:/items/" + id;
    }

    /** 发布者通过 / 拒绝申请 */
    @PostMapping("/claims/{id}/handle")
    public String handle(@PathVariable Long id,
                         @RequestParam boolean approve,
                         @RequestParam(required = false) Long itemId,
                         HttpSession session,
                         RedirectAttributes ra) {
        claimService.handle(id, approve, SessionUtils.requireUser(session));
        ra.addFlashAttribute("msg", approve ? "已通过该认领申请，信息状态更新为「已认领」" : "已拒绝该认领申请");
        return itemId != null ? "redirect:/items/" + itemId : "redirect:/my/received";
    }
}
