package com.campus.lostfound.entity;

/**
 * 信息状态：待认领 / 已认领 / 已关闭。
 */
public enum ItemStatus {

    PUBLISHED("待认领", "信息有效，物品尚未被认领"),
    CLAIMED("已认领", "物品已归还失主或已被领取"),
    CLOSED("已关闭", "信息已失效或被发布者关闭");

    private final String label;
    private final String description;

    ItemStatus(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    public String getCode() {
        return name().toLowerCase();
    }
}
