package com.whut.lostfoundsys.service;

import com.whut.lostfoundsys.common.result.PageView;
import com.whut.lostfoundsys.model.dto.ClaimSubmitDTO;
import com.whut.lostfoundsys.model.entity.ClaimApplication;

/**
 * 认领业务接口 — 核心审核流程
 */
public interface ClaimService {

    /** 提交认领申请 */
    ClaimApplication apply(Long userId, ClaimSubmitDTO dto);

    /** 查询我的认领记录 */
    PageView<ClaimApplication> listMyApplications(Long userId, int page, int size);

    /** 管理员：分页查询待审核列表 */
    PageView<ClaimApplication> listPending(int page, int size);

    /** 管理员：审核通过 */
    void approve(Long claimId, Long reviewerId, String comment);

    /** 管理员：驳回申请 */
    void reject(Long claimId, Long reviewerId, String comment);

    /** 物主：查看自己物品收到的认领 */
    PageView<ClaimApplication> listClaimsToMe(Long userId, int page, int size);

    /** 物主：批准认领 */
    void ownerApprove(Long claimId, Long ownerId);

    /** 物主：驳回认领 */
    void ownerReject(Long claimId, Long ownerId, String comment);
}
