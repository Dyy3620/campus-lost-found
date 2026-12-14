package com.campus.lostfound.dto;

import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 查询条件对象的单元测试（不依赖数据库，可直接 mvn test 运行）。
 */
class ItemQueryTest {

    @Test
    @DisplayName("页码从 1 开始，转换成 Spring Data 需要的 0 基下标")
    void pageIndexIsZeroBased() {
        ItemQuery query = new ItemQuery();
        query.setPage(1);
        assertEquals(0, query.getPageIndex());

        query.setPage(3);
        assertEquals(2, query.getPageIndex());

        query.setPage(-5);
        assertEquals(0, query.getPageIndex(), "非法页码应回落到第一页");
    }

    @Test
    @DisplayName("关键词为空时归一化成空串，避免 SQL 中拼出 null")
    void keywordIsNormalized() {
        ItemQuery query = new ItemQuery();
        query.setKeyword(null);
        assertEquals("", query.getNormalizedKeyword());

        query.setKeyword("  雨伞  ");
        assertEquals("雨伞", query.getNormalizedKeyword());
    }

    @Test
    @DisplayName("只要有一个条件就视为已筛选")
    void filteredFlag() {
        ItemQuery query = new ItemQuery();
        assertFalse(query.isFiltered());

        query.setItemType(ItemType.LOST);
        assertTrue(query.isFiltered());

        query.setItemType(null);
        query.setStatus(ItemStatus.PUBLISHED);
        assertTrue(query.isFiltered());
    }

    @Test
    @DisplayName("按类型构造查询条件")
    void ofFactory() {
        ItemQuery query = ItemQuery.of(ItemType.FOUND);
        assertEquals(ItemType.FOUND, query.getItemType());
        assertTrue(query.isFiltered());
    }
}
