package com.campus.lostfound.dto;

import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 新增 / 修改失物招领信息的表单对象（与实体解耦，便于校验）。
 */
public class ItemForm {

    private Long id;

    @NotBlank(message = "标题不能为空")
    @Size(max = 80, message = "标题不能超过 80 个字")
    private String title;

    @NotNull(message = "请选择信息类型")
    private ItemType itemType = ItemType.LOST;

    @NotNull(message = "请选择物品分类")
    private Long categoryId;

    @NotNull(message = "请选择丢失/拾取时间")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime happenTime;

    @NotBlank(message = "地点不能为空")
    @Size(max = 120, message = "地点不能超过 120 个字")
    private String location;

    @Size(max = 1000, message = "描述不能超过 1000 个字")
    private String description;

    @NotBlank(message = "联系人不能为空")
    @Size(max = 40, message = "联系人不能超过 40 个字")
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入 11 位手机号")
    private String contactPhone;

    private ItemStatus status = ItemStatus.PUBLISHED;

    /** 由实体转换为表单，供"修改"页面回显 */
    public static ItemForm from(Item item) {
        ItemForm form = new ItemForm();
        form.setId(item.getId());
        form.setTitle(item.getTitle());
        form.setItemType(item.getItemType());
        form.setCategoryId(item.getCategory() == null ? null : item.getCategory().getId());
        form.setHappenTime(item.getHappenTime());
        form.setLocation(item.getLocation());
        form.setDescription(item.getDescription());
        form.setContactName(item.getContactName());
        form.setContactPhone(item.getContactPhone());
        form.setStatus(item.getStatus());
        return form;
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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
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
}
