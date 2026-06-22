package com.whut.lostfoundsys.controller;

import com.whut.lostfoundsys.common.result.ApiResult;
import com.whut.lostfoundsys.model.entity.GoodsCategory;
import com.whut.lostfoundsys.service.CategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 分类控制器（公开接口）
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * 获取全部分类列表（公开）
     */
    @GetMapping
    public ApiResult<List<GoodsCategory>> list() {
        return ApiResult.ok(categoryService.listAll());
    }
}
