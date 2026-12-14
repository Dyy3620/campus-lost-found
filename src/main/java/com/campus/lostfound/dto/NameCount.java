package com.campus.lostfound.dto;

/**
 * 统计图中的一个条目：名称 + 数量 + 用于绘制条形图的百分比。
 */
public class NameCount {

    private final String label;
    private final long count;
    /** 占最大值的百分比，用于控制 CSS 条形宽度 */
    private final int percent;
    /** 附加样式类，用于区分颜色 */
    private final String cssClass;

    public NameCount(String label, long count, int percent, String cssClass) {
        this.label = label;
        this.count = count;
        this.percent = percent;
        this.cssClass = cssClass;
    }

    public static NameCount of(String label, long count, long max, String cssClass) {
        int percent = max <= 0 ? 0 : (int) Math.round(count * 100.0 / max);
        return new NameCount(label, count, Math.max(percent, 2), cssClass);
    }

    public String getLabel() {
        return label;
    }

    public long getCount() {
        return count;
    }

    public int getPercent() {
        return percent;
    }

    public String getCssClass() {
        return cssClass;
    }
}
