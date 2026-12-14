package com.campus.lostfound.controller;

import com.campus.lostfound.service.CategoryService;
import com.campus.lostfound.service.ItemService;
import com.campus.lostfound.service.StatsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 首页与数据统计页。
 */
@Controller
public class HomeController {

    private final ItemService itemService;
    private final CategoryService categoryService;
    private final StatsService statsService;

    public HomeController(ItemService itemService,
                          CategoryService categoryService,
                          StatsService statsService) {
        this.itemService = itemService;
        this.categoryService = categoryService;
        this.statsService = statsService;
    }

    /** 网站首页 */
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("latestItems", itemService.latest());
        model.addAttribute("categories", categoryService.listAll());
        model.addAttribute("stats", statsService.overview());
        return "index";
    }

    /** 数据统计页 */
    @GetMapping("/stats")
    public String stats(Model model) {
        model.addAttribute("stats", statsService.overview());
        return "stats";
    }
}
