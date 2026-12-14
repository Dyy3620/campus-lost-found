package com.campus.lostfound.dto;

import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;

/**
 * 列表页的查询条件（对应 url 上的查询参数，由 Spring MVC 自动绑定）。
 */
public class ItemQuery {

    /** 关键词：匹配标题、地点、描述 */
    private String keyword = "";

    /** 信息类型，可空 */
    private ItemType itemType;

    /** 分类 id，可空 */
    private Long categoryId;

    /** 状态，可空 */
    private ItemStatus status;

    /** 当前页码，从 1 开始（页面展示习惯） */
    private int page = 1;

    /** 每页条数 */
    private int size = 8;

    public static ItemQuery of(ItemType itemType) {
        ItemQuery q = new ItemQuery();
        q.setItemType(itemType);
        return q;
    }

    /** 转换为 Spring Data 使用的 0 基下标 */
    public int getPageIndex() {
        return Math.max(page, 1) - 1;
    }

    public String getNormalizedKeyword() {
        return keyword == null ? "" : keyword.strip();
    }

    /** 是否处于"筛选"状态，用于页面提示 */
    public boolean isFiltered() {
        return !getNormalizedKeyword().isEmpty()
                || itemType != null
                || categoryId != null
                || status != null;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public ItemType getItemType() {
        return itemType;
    }

    public void setItemType(ItemType itemType) {
        this.itemType = itemType;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        // 每页条数做上下限保护，避免非法参数导致分页异常
        if (size < 1) {
            this.size = 8;
        } else if (size > 50) {
            this.size = 50;
        } else {
            this.size = size;
        }
    }
}
