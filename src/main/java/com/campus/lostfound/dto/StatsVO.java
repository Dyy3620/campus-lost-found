package com.campus.lostfound.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据统计页使用的视图对象。
 */
public class StatsVO {

    private long totalItems;
    private long lostCount;
    private long foundCount;
    private long publishedCount;
    private long claimedCount;
    private long closedCount;
    private long todayCount;
    private long userCount;
    private long pendingClaimCount;

    private List<NameCount> categoryStats = new ArrayList<>();
    private List<NameCount> typeStats = new ArrayList<>();
    private List<NameCount> statusStats = new ArrayList<>();

    /** 认领率（已认领 / 总数），用于页面展示 */
    public int getClaimRate() {
        if (totalItems <= 0) {
            return 0;
        }
        return (int) Math.round(claimedCount * 100.0 / totalItems);
    }

    public long getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(long totalItems) {
        this.totalItems = totalItems;
    }

    public long getLostCount() {
        return lostCount;
    }

    public void setLostCount(long lostCount) {
        this.lostCount = lostCount;
    }

    public long getFoundCount() {
        return foundCount;
    }

    public void setFoundCount(long foundCount) {
        this.foundCount = foundCount;
    }

    public long getPublishedCount() {
        return publishedCount;
    }

    public void setPublishedCount(long publishedCount) {
        this.publishedCount = publishedCount;
    }

    public long getClaimedCount() {
        return claimedCount;
    }

    public void setClaimedCount(long claimedCount) {
        this.claimedCount = claimedCount;
    }

    public long getClosedCount() {
        return closedCount;
    }

    public void setClosedCount(long closedCount) {
        this.closedCount = closedCount;
    }

    public long getTodayCount() {
        return todayCount;
    }

    public void setTodayCount(long todayCount) {
        this.todayCount = todayCount;
    }

    public long getUserCount() {
        return userCount;
    }

    public void setUserCount(long userCount) {
        this.userCount = userCount;
    }

    public long getPendingClaimCount() {
        return pendingClaimCount;
    }

    public void setPendingClaimCount(long pendingClaimCount) {
        this.pendingClaimCount = pendingClaimCount;
    }

    public List<NameCount> getCategoryStats() {
        return categoryStats;
    }

    public void setCategoryStats(List<NameCount> categoryStats) {
        this.categoryStats = categoryStats;
    }

    public List<NameCount> getTypeStats() {
        return typeStats;
    }

    public void setTypeStats(List<NameCount> typeStats) {
        this.typeStats = typeStats;
    }

    public List<NameCount> getStatusStats() {
        return statusStats;
    }

    public void setStatusStats(List<NameCount> statusStats) {
        this.statusStats = statusStats;
    }
}
