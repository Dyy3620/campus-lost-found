package com.campus.lostfound.service;

import com.campus.lostfound.dto.ItemForm;
import com.campus.lostfound.dto.ItemQuery;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.User;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 失物招领信息服务接口（业务层）。
 */
public interface ItemService {

    /** 条件查询 + 分页 */
    Page<Item> search(ItemQuery query);

    /** 根据 id 查询，不存在时抛出业务异常 */
    Item getById(Long id);

    /** 发布新信息 */
    Item create(ItemForm form, User publisher);

    /** 修改信息（仅发布者或管理员） */
    Item update(Long id, ItemForm form, User operator);

    /** 删除信息（仅发布者或管理员） */
    void delete(Long id, User operator);

    /** 我发布的信息 */
    Page<Item> findByPublisher(Long publisherId, int page, int size);

    /** 首页展示的最新信息 */
    List<Item> latest();

    /** 修改信息状态（仅发布者或管理员） */
    void changeStatus(Long id, ItemStatus status, User operator);
}
