package com.whut.lostfoundsys.service;

import com.whut.lostfoundsys.model.entity.GoodsCategory;

import java.util.List;

/**
 * 分类业务接口
 */
public interface CategoryService {

    /** 查询全部分类 */
    List<GoodsCategory> listAll();

    /** 新增分类（管理员） */
    GoodsCategory create(GoodsCategory category);

    /** 更新分类（管理员） */
    GoodsCategory update(Long id, GoodsCategory category);

    /** 删除分类（管理员），需验证分类下无物品 */
    void delete(Long id);
}
