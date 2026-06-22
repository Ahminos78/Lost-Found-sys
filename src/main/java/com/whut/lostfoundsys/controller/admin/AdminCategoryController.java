package com.whut.lostfoundsys.controller.admin;

import com.whut.lostfoundsys.common.result.ApiResult;
import com.whut.lostfoundsys.model.entity.GoodsCategory;
import com.whut.lostfoundsys.service.CategoryService;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台：分类管理
 */
@RestController
@RequestMapping("/api/admin/categories")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * 新增分类
     */
    @PostMapping
    public ApiResult<GoodsCategory> create(@RequestBody GoodsCategory category) {
        return ApiResult.ok("分类创建成功", categoryService.create(category));
    }

    /**
     * 更新分类
     */
    @PutMapping("/{id}")
    public ApiResult<Void> update(@PathVariable Long id, @RequestBody GoodsCategory category) {
        categoryService.update(id, category);
        return ApiResult.ok();
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ApiResult.ok();
    }
}
