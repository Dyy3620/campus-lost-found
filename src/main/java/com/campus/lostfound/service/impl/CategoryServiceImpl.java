package com.campus.lostfound.service.impl;

import com.campus.lostfound.entity.Category;
import com.campus.lostfound.exception.BizException;
import com.campus.lostfound.repository.CategoryRepository;
import com.campus.lostfound.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 分类服务实现。
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> listAll() {
        return categoryRepository.findAllByOrderBySortOrderAscIdAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new BizException("所选分类不存在"));
    }
}
