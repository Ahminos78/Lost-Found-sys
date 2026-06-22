package com.whut.lostfoundsys.mapper;

import com.whut.lostfoundsys.model.entity.LostArticle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleMapper {

    /** 发布物品 */
    int insert(LostArticle article);

    /** 查询物品详情 */
    LostArticle selectById(@Param("id") Long id);

    /** 动态条件分页查询列表*/
    List<LostArticle> selectArticleList(@Param("type") String type,
                                        @Param("status") String status,
                                        @Param("categoryId") Long categoryId,
                                        @Param("keyword") String keyword,
                                        @Param("location") String location,
                                        @Param("offset") int offset,
                                        @Param("size") int size);

    /** 统计列表总数 */
    long countArticleList(@Param("type") String type,
                          @Param("status") String status,
                          @Param("categoryId") Long categoryId,
                          @Param("keyword") String keyword,
                          @Param("location") String location);

    /** 查询我的发布 */
    List<LostArticle> selectMyArticles(@Param("userId") Long userId,
                                        @Param("type") String type,
                                        @Param("offset") int offset,
                                        @Param("size") int size);

    /** 统计我的发布数量 */
    long countMyArticles(@Param("userId") Long userId,
                         @Param("type") String type);

    /** 更新物品信息（动态SET） */
    int update(LostArticle article);

    /** 删除物品 */
    int deleteById(@Param("id") Long id);

    /** 更新物品状态 */
    int updateState(@Param("id") Long id,
                    @Param("state") String state,
                    @Param("claimantId") Long claimantId);

    /** 24小时内重复发布检测 */
    int countRecentDuplicate(@Param("userId") Long userId,
                             @Param("type") String type,
                             @Param("title") String title);

    /** 批量过期：定时任务调用 */
    int batchExpire();

    /** 查询已过期的待认领物品（用于发送通知） */
    List<LostArticle> selectExpiredPending();
}
