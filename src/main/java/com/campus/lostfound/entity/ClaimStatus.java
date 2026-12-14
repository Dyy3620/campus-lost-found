package com.campus.lostfound.entity;

/**
 * 认领申请状态：待处理 / 已通过 / 已拒绝。
 */
public enum ClaimStatus {

    PENDING("待处理"),
    APPROVED("已通过"),
    REJECTED("已拒绝");

    private final String label;

    ClaimStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public String getCode() {
        return name().toLowerCase();
    }
}
