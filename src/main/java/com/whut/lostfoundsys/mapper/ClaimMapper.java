package com.whut.lostfoundsys.mapper;

import com.whut.lostfoundsys.model.entity.ClaimApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 认领申请Mapper —— 核心审核SQL，全部手写XML
 */
@Mapper
public interface ClaimMapper {

    /** 提交认领申请 */
    int insert(ClaimApplication claim);

    /** 查询认领详情（联表：物品标题+申请人名） */
    ClaimApplication selectById(@Param("id") Long id);

    /** 查询某物品的全部认领记录 */
    List<ClaimApplication> selectByArticleId(@Param("articleId") Long articleId);

    /** 分页查询待审核列表（联表） */
    List<ClaimApplication> selectPendingList(@Param("offset") int offset,
                                              @Param("size") int size);

    /** 统计待审核数量 */
    long countPending();

    /** 分页查询我的认领 */
    List<ClaimApplication> selectMyApplications(@Param("userId") Long userId,
                                                 @Param("offset") int offset,
                                                 @Param("size") int size);

    /** 统计我的认领数量 */
    long countMyApplications(@Param("userId") Long userId);

    /** 审核：更新认领状态 */
    int updateReview(@Param("id") Long id,
                     @Param("state") String state,
                     @Param("reviewerId") Long reviewerId,
                     @Param("comment") String comment);

    /** 防重复申请：同一用户对同一物品的申请次数 */
    int countByUserAndArticle(@Param("articleId") Long articleId,
                              @Param("applicantId") Long applicantId);

    /** 查询我发布的物品收到的认领申请 */
    List<ClaimApplication> selectClaimsToMe(@Param("userId") Long userId,
                                            @Param("offset") int offset,
                                            @Param("size") int size);

    /** 统计我收到的认领申请 */
    long countClaimsToMe(@Param("userId") Long userId);

    /** 管理员：全部认领列表（可按状态筛选） */
    List<ClaimApplication> selectAllList(@Param("status") String status,
                                         @Param("offset") int offset,
                                         @Param("size") int size);

    long countAllList(@Param("status") String status);

    /** 管理员：评价认领 */
    int updateEndorsed(@Param("id") Long id, @Param("endorsed") Integer endorsed);
}
