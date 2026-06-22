package com.whut.lostfoundsys.controller;

import com.whut.lostfoundsys.common.result.ApiResult;
import com.whut.lostfoundsys.common.result.PageView;
import com.whut.lostfoundsys.model.dto.ArticlePostDTO;
import com.whut.lostfoundsys.model.dto.ArticleQuery;
import com.whut.lostfoundsys.model.entity.LostArticle;
import com.whut.lostfoundsys.security.UserContext;
import com.whut.lostfoundsys.service.ArticleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 物品控制器（公共 + 用户操作）
 */
@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /**
     * 首页：分页查询物品列表（公开，仅返回待认领状态）
     */
    @GetMapping
    public ApiResult<PageView<LostArticle>> list(ArticleQuery query) {
        PageView<LostArticle> page = articleService.listPublic(query);
        return ApiResult.ok(page);
    }

    /**
     * 物品详情（公开）
     */
    @GetMapping("/{id}")
    public ApiResult<LostArticle> detail(@PathVariable Long id) {
        LostArticle article = articleService.getDetail(id);
        return ApiResult.ok(article);
    }

    /**
     * 发布物品（需登录）
     */
    @PostMapping
    public ApiResult<LostArticle> publish(@Valid @RequestBody ArticlePostDTO dto) {
        LostArticle article = articleService.publish(UserContext.currentUserId(), dto);
        return ApiResult.ok("发布成功", article);
    }

    /**
     * 编辑物品（发布者或管理员）
     */
    @PutMapping("/{id}")
    public ApiResult<Void> update(@PathVariable Long id,
                                   @Valid @RequestBody ArticlePostDTO dto) {
        articleService.update(id, UserContext.currentUserId(), dto);
        return ApiResult.ok();
    }

    /**
     * 删除物品（发布者或管理员）
     */
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        articleService.delete(id, UserContext.currentUserId());
        return ApiResult.ok();
    }

    /**
     * 我的发布列表
     */
    @GetMapping("/my")
    public ApiResult<PageView<LostArticle>> myArticles(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageView<LostArticle> pageView = articleService.listMyArticles(
                UserContext.currentUserId(), type, page, size);
        return ApiResult.ok(pageView);
    }
}
