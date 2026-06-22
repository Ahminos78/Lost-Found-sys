package com.whut.lostfoundsys.service.impl;

import com.whut.lostfoundsys.common.exception.AppException;
import com.whut.lostfoundsys.mapper.CategoryMapper;
import com.whut.lostfoundsys.model.entity.GoodsCategory;
import com.whut.lostfoundsys.service.CategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类业务实现
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryServiceImpl.class);

    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<GoodsCategory> listAll() {
        return categoryMapper.selectAll();
    }

    @Override
    public GoodsCategory create(GoodsCategory category) {
        categoryMapper.insert(category);
        log.info("分类创建: name={}", category.getCategoryName());
        return category;
    }

    @Override
    public GoodsCategory update(Long id, GoodsCategory category) {
        GoodsCategory existing = categoryMapper.selectById(id);
        if (existing == null) {
            throw new AppException("分类不存在");
        }
        category.setId(id);
        categoryMapper.update(category);
        log.info("分类更新: id={}", id);
        return category;
    }

    @Override
    public void delete(Long id) {
        GoodsCategory existing = categoryMapper.selectById(id);
        if (existing == null) {
            throw new AppException("分类不存在");
        }
        // 检查分类下是否有关联物品
        int count = categoryMapper.countArticlesByCategory(id);
        if (count > 0) {
            throw new AppException("该分类下还有" + count + "件物品，无法删除");
        }
        categoryMapper.deleteById(id);
        log.info("分类删除: id={}", id);
    }
}
