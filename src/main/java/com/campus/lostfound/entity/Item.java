package com.campus.lostfound.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * 失物招领信息 —— 平台的核心业务数据。
 *
 * <p>一条信息既可以表达"我丢了东西"（寻物启事），也可以表达"我捡到了东西"（失物招领）。</p>
 */
@Entity
@Table(name = "t_item")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 信息标题，如"图书馆三楼丢失黑色雨伞" */
    @Column(nullable = false, length = 80)
    private String title;

    /** 信息类型：寻物启事 / 失物招领 */
    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false, length = 16)
    private ItemType itemType;

    /** 物品分类，多对一 */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /** 丢失 / 拾取时间 */
    @Column(name = "happen_time", nullable = false)
    private LocalDateTime happenTime;

    /** 丢失 / 拾取地点 */
    @Column(nullable = false, length = 120)
    private String location;

    /** 物品描述：颜色、特征、里面的东西等 */
    @Column(length = 1000)
    private String description;

    /** 联系人姓名 */
    @Column(name = "contact_name", length = 40)
    private String contactName;

    /** 联系人电话 */
    @Column(name = "contact_phone", length = 30)
    private String contactPhone;

    /** 信息状态：待认领 / 已认领 / 已关闭 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ItemStatus status = ItemStatus.PUBLISHED;

    /** 发布者，多对一 */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "publisher_id", nullable = false)
    private User publisher;

    /** 发布时间 */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** 最后修改时间 */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
        if (status == null) {
            status = ItemStatus.PUBLISHED;
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /** 是否处于待认领状态 */
    public boolean isPublished() {
        return status == ItemStatus.PUBLISHED;
    }

    /** 是否已被认领 */
    public boolean isClaimed() {
        return status == ItemStatus.CLAIMED;
    }

    /** 判断当前信息是否由指定用户发布 */
    public boolean isOwnedBy(Long userId) {
        return userId != null && publisher != null && userId.equals(publisher.getId());
    }

    /** 列表页展示用的描述摘要 */
    public String getSummary() {
        if (description == null || description.isBlank()) {
            return "暂无详细描述";
        }
        String text = description.strip();
        return text.length() > 60 ? text.substring(0, 60) + "…" : text;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public ItemType getItemType() {
        return itemType;
    }

    public void setItemType(ItemType itemType) {
        this.itemType = itemType;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public LocalDateTime getHappenTime() {
        return happenTime;
    }

    public void setHappenTime(LocalDateTime happenTime) {
        this.happenTime = happenTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    public User getPublisher() {
        return publisher;
    }

    public void setPublisher(User publisher) {
        this.publisher = publisher;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
