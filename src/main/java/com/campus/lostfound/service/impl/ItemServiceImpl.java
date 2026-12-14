package com.campus.lostfound.service.impl;

import com.campus.lostfound.dto.ItemForm;
import com.campus.lostfound.dto.ItemQuery;
import com.campus.lostfound.entity.Category;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.exception.BizException;
import com.campus.lostfound.repository.CategoryRepository;
import com.campus.lostfound.repository.ClaimRepository;
import com.campus.lostfound.repository.ItemRepository;
import com.campus.lostfound.service.ItemService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 失物招领信息服务实现：承载核心业务规则。
 */
@Service
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final ClaimRepository claimRepository;

    public ItemServiceImpl(ItemRepository itemRepository,
                           CategoryRepository categoryRepository,
                           ClaimRepository claimRepository) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.claimRepository = claimRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Item> search(ItemQuery query) {
        Pageable pageable = PageRequest.of(query.getPageIndex(), query.getSize(),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return itemRepository.search(query.getNormalizedKeyword(), query.getItemType(),
                query.getCategoryId(), query.getStatus(), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Item getById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new BizException("该失物招领信息不存在或已被删除"));
    }

    @Override
    @Transactional
    public Item create(ItemForm form, User publisher) {
        Item item = new Item();
        applyForm(item, form);
        item.setPublisher(publisher);
        item.setStatus(ItemStatus.PUBLISHED);
        return itemRepository.save(item);
    }

    @Override
    @Transactional
    public Item update(Long id, ItemForm form, User operator) {
        Item item = getById(id);
        checkOwnership(item, operator);
        applyForm(item, form);
        if (form.getStatus() != null) {
            item.setStatus(form.getStatus());
        }
        return itemRepository.save(item);
    }

    @Override
    @Transactional
    public void delete(Long id, User operator) {
        Item item = getById(id);
        checkOwnership(item, operator);
        // 先删除该信息下的认领申请，避免外键约束冲突
        claimRepository.deleteByItemId(id);
        itemRepository.delete(item);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Item> findByPublisher(Long publisherId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 1) - 1, size,
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return itemRepository.findByPublisherId(publisherId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Item> latest() {
        return itemRepository.findTop6ByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional
    public void changeStatus(Long id, ItemStatus status, User operator) {
        Item item = getById(id);
        checkOwnership(item, operator);
        item.setStatus(status);
        itemRepository.save(item);
    }

    /** 把表单数据写入实体（新增与修改共用） */
    private void applyForm(Item item, ItemForm form) {
        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new BizException("所选分类不存在"));
        item.setTitle(form.getTitle().strip());
        item.setItemType(form.getItemType());
        item.setCategory(category);
        item.setHappenTime(form.getHappenTime());
        item.setLocation(form.getLocation().strip());
        item.setDescription(form.getDescription() == null ? null : form.getDescription().strip());
        item.setContactName(form.getContactName().strip());
        item.setContactPhone(form.getContactPhone().strip());
    }

    /** 只有发布者本人或管理员才能修改 / 删除 */
    private void checkOwnership(Item item, User operator) {
        if (operator == null) {
            throw new BizException("请先登录后再操作");
        }
        if (!item.isOwnedBy(operator.getId()) && !operator.isAdmin()) {
            throw new BizException("只能操作自己发布的信息");
        }
    }
}
