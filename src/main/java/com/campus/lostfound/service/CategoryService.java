package com.campus.lostfound.service;

import com.campus.lostfound.entity.Category;

import java.util.List;

/**
 * 分类服务接口。
 */
public interface CategoryService {

    List<Category> listAll();

    Category getById(Long id);
}
