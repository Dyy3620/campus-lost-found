package com.campus.lostfound.entity;

/**
 * 信息类型：寻物启事（我丢了东西）/ 失物招领（我捡到东西）。
 */
public enum ItemType {

    LOST("寻物启事", "我丢失了物品，希望有人归还"),
    FOUND("失物招领", "我捡到了物品，等待失主认领");

    private final String label;
    private final String description;

    ItemType(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    /** 前端用于拼接样式类名：LOST -> badge-lost */
    public String getCode() {
        return name().toLowerCase();
    }
}
