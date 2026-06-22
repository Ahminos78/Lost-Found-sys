package com.whut.lostfoundsys.controller.admin;

import com.whut.lostfoundsys.common.result.ApiResult;
import com.whut.lostfoundsys.common.result.PageView;
import com.whut.lostfoundsys.model.dto.ArticleQuery;
import com.whut.lostfoundsys.model.entity.LostArticle;
import com.whut.lostfoundsys.service.ArticleService;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台：物品管理
 */
@RestController
@RequestMapping("/api/admin/articles")
public class AdminArticleController {

    private final ArticleService articleService;

    public AdminArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /**
     * 全部物品分页查询（含全部状态）
     */
    @GetMapping
    public ApiResult<PageView<LostArticle>> list(ArticleQuery query) {
        return ApiResult.ok(articleService.adminList(query));
    }

    /**
     * 手动下架物品
     */
    @PutMapping("/{id}/expire")
    public ApiResult<Void> expire(@PathVariable Long id) {
        articleService.adminExpire(id);
        return ApiResult.ok();
    }
}
