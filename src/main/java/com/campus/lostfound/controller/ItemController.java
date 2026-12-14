package com.campus.lostfound.controller;

import com.campus.lostfound.common.SessionUtils;
import com.campus.lostfound.dto.ItemForm;
import com.campus.lostfound.dto.ItemQuery;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.exception.BizException;
import com.campus.lostfound.service.CategoryService;
import com.campus.lostfound.service.ClaimService;
import com.campus.lostfound.service.ItemService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 失物招领信息控制器：列表查询、详情、新增、修改、删除。
 */
@Controller
@RequestMapping("/items")
public class ItemController {

    private final ItemService itemService;
    private final CategoryService categoryService;
    private final ClaimService claimService;

    public ItemController(ItemService itemService,
                          CategoryService categoryService,
                          ClaimService claimService) {
        this.itemService = itemService;
        this.categoryService = categoryService;
        this.claimService = claimService;
    }

    /** 列表 + 条件查询 + 分页 */
    @GetMapping
    public String list(@ModelAttribute("query") ItemQuery query, Model model) {
        model.addAttribute("page", itemService.search(query));
        model.addAttribute("categories", categoryService.listAll());
        model.addAttribute("itemTypes", ItemType.values());
        model.addAttribute("statuses", ItemStatus.values());
        return "items/list";
    }

    /** 详情页 */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, HttpSession session) {
        Item item = itemService.getById(id);
        User me = SessionUtils.currentUser(session);
        boolean owner = me != null && (item.isOwnedBy(me.getId()) || me.isAdmin());
        model.addAttribute("item", item);
        model.addAttribute("owner", owner);
        model.addAttribute("claims", owner ? claimService.listByItem(id) : List.of());
        model.addAttribute("claimForm", new com.campus.lostfound.dto.ClaimForm());
        model.addAttribute("applied", me != null && claimService.hasApplied(id, me.getId()));
        return "items/detail";
    }

    /** 新增页面 */
    @GetMapping("/new")
    public String createForm(Model model, HttpSession session) {
        User me = SessionUtils.requireUser(session);
        ItemForm form = new ItemForm();
        form.setContactName(me.getRealName());
        form.setContactPhone(me.getPhone());
        form.setHappenTime(LocalDateTime.now().withSecond(0).withNano(0));
        prepareFormModel(model);
        model.addAttribute("form", form);
        return "items/form";
    }

    /** 提交新增 */
    @PostMapping
    public String create(@Valid @ModelAttribute("form") ItemForm form,
                         BindingResult binding,
                         HttpSession session,
                         Model model,
                         RedirectAttributes ra) {
        if (binding.hasErrors()) {
            prepareFormModel(model);
            return "items/form";
        }
        User me = SessionUtils.requireUser(session);
        Item item = itemService.create(form, me);
        ra.addFlashAttribute("msg", "发布成功，信息编号 #" + item.getId());
        return "redirect:/items/" + item.getId();
    }

    /** 修改页面 */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, HttpSession session) {
        User me = SessionUtils.requireUser(session);
        Item item = itemService.getById(id);
        if (!item.isOwnedBy(me.getId()) && !me.isAdmin()) {
            throw new BizException("只能修改自己发布的信息");
        }
        prepareFormModel(model);
        model.addAttribute("form", ItemForm.from(item));
        return "items/form";
    }

    /** 提交修改 */
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") ItemForm form,
                         BindingResult binding,
                         HttpSession session,
                         Model model,
                         RedirectAttributes ra) {
        if (binding.hasErrors()) {
            form.setId(id);
            prepareFormModel(model);
            return "items/form";
        }
        itemService.update(id, form, SessionUtils.requireUser(session));
        ra.addFlashAttribute("msg", "信息修改成功");
        return "redirect:/items/" + id;
    }

    /** 删除 */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        itemService.delete(id, SessionUtils.requireUser(session));
        ra.addFlashAttribute("msg", "信息已删除");
        return "redirect:/items";
    }

    /** 表单页面需要的下拉数据 */
    private void prepareFormModel(Model model) {
        model.addAttribute("categories", categoryService.listAll());
        model.addAttribute("itemTypes", ItemType.values());
        model.addAttribute("statuses", ItemStatus.values());
    }
}
