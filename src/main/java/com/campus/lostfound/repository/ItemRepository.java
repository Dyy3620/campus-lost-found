package com.campus.lostfound.repository;

import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 失物招领信息数据访问层。
 */
public interface ItemRepository extends JpaRepository<Item, Long> {

    /**
     * 多条件组合查询（关键词、类型、分类、状态均可为空）。
     * JPQL 中用 "参数 = ''" / "参数 is null" 的方式实现动态条件拼接。
     */
    @Query("""
            select i from Item i
            where (:keyword = '' or lower(i.title) like lower(concat('%', :keyword, '%'))
                   or lower(i.location) like lower(concat('%', :keyword, '%'))
                   or lower(i.description) like lower(concat('%', :keyword, '%')))
              and (:itemType is null or i.itemType = :itemType)
              and (:categoryId is null or i.category.id = :categoryId)
              and (:status is null or i.status = :status)
            """)
    Page<Item> search(@Param("keyword") String keyword,
                      @Param("itemType") ItemType itemType,
                      @Param("categoryId") Long categoryId,
                      @Param("status") ItemStatus status,
                      Pageable pageable);

    Page<Item> findByPublisherId(Long publisherId, Pageable pageable);

    List<Item> findTop6ByOrderByCreatedAtDesc();

    Page<Item> findByStatusOrderByCreatedAtDesc(ItemStatus status, Pageable pageable);

    long countByStatus(ItemStatus status);

    long countByItemType(ItemType itemType);

    long countByCreatedAtAfter(LocalDateTime time);

    /** 按分类统计数量：返回 [分类名, 数量] */
    @Query("select i.category.name, count(i) from Item i group by i.category.name order by count(i) desc")
    List<Object[]> countGroupByCategory();

    /** 按类型统计数量：返回 [ItemType, 数量] */
    @Query("select i.itemType, count(i) from Item i group by i.itemType")
    List<Object[]> countGroupByType();

    /** 按状态统计数量：返回 [ItemStatus, 数量] */
    @Query("select i.status, count(i) from Item i group by i.status")
    List<Object[]> countGroupByStatus();
}
