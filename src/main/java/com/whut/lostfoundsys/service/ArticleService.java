package com.whut.lostfoundsys.service;

import com.whut.lostfoundsys.common.result.PageView;
import com.whut.lostfoundsys.model.dto.ArticlePostDTO;
import com.whut.lostfoundsys.model.dto.ArticleQuery;
import com.whut.lostfoundsys.model.entity.LostArticle;

/**
 * 物品业务接口 — 核心业务层
 */
public interface ArticleService {

    /** 发布失物/拾物 */
    LostArticle publish(Long userId, ArticlePostDTO dto);

    /** 查询物品详情 */
    LostArticle getDetail(Long id);

    /** 分页条件查询列表（首页） */
    PageView<LostArticle> listPublic(ArticleQuery query);

    /** 我的发布列表 */
    PageView<LostArticle> listMyArticles(Long userId, String type, int page, int size);

    /** 编辑物品 */
    LostArticle update(Long id, Long userId, ArticlePostDTO dto);

    /** 删除物品 */
    void delete(Long id, Long userId);

    /** 管理员：分页查询全部物品 */
    PageView<LostArticle> adminList(ArticleQuery query);

    /** 管理员：手动下架（过期）物品 */
    void adminExpire(Long id);
}
