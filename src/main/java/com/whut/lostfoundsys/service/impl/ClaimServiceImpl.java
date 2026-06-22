package com.whut.lostfoundsys.service.impl;

import com.whut.lostfoundsys.common.constant.ApplicationState;
import com.whut.lostfoundsys.common.constant.ArticleState;
import com.whut.lostfoundsys.common.exception.AppException;
import com.whut.lostfoundsys.common.result.PageView;
import com.whut.lostfoundsys.mapper.ArticleMapper;
import com.whut.lostfoundsys.mapper.ClaimMapper;
import com.whut.lostfoundsys.mapper.UserMapper;
import com.whut.lostfoundsys.model.dto.ClaimSubmitDTO;
import com.whut.lostfoundsys.model.entity.ClaimApplication;
import com.whut.lostfoundsys.model.entity.LostArticle;
import com.whut.lostfoundsys.service.ClaimService;
import com.whut.lostfoundsys.service.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 认领业务实现 — 核心审核流程
 *
 * 业务规则：
 * 1. 用户不能认领自己发布的物品
 * 2. 同一用户不能对同一物品重复申请
 * 3. 只能认领状态为PENDING（待认领）的物品
 * 4. 审核通过后物品状态同步变更为CLAIMED
 */
@Service
public class ClaimServiceImpl implements ClaimService {

    private static final Logger log = LoggerFactory.getLogger(ClaimServiceImpl.class);

    private final ClaimMapper claimMapper;
    private final ArticleMapper articleMapper;
    private final MessageService messageService;
    private final UserMapper userMapper;

    public ClaimServiceImpl(ClaimMapper claimMapper,
                            ArticleMapper articleMapper,
                            MessageService messageService,
                            UserMapper userMapper) {
        this.claimMapper = claimMapper;
        this.articleMapper = articleMapper;
        this.messageService = messageService;
        this.userMapper = userMapper;
    }

    @Override
    public ClaimApplication apply(Long userId, ClaimSubmitDTO dto) {
        // 1. 查询物品信息
        LostArticle article = articleMapper.selectById(dto.getArticleId());
        if (article == null) {
            throw new AppException("物品不存在");
        }

        // 2. 不能认领自己的物品
        if (article.getPublisherId().equals(userId)) {
            throw new AppException("不能认领自己发布的物品");
        }

        // 3. 物品状态必须为待认领
        if (!ArticleState.PENDING.name().equals(article.getArticleState())) {
            throw new AppException("该物品已被认领或已过期，无法申请认领");
        }

        // 4. 防止重复申请
        int existingCount = claimMapper.countByUserAndArticle(dto.getArticleId(), userId);
        if (existingCount > 0) {
            throw new AppException("您已提交过认领申请，请勿重复提交");
        }

        // 5. 创建认领申请
        ClaimApplication claim = new ClaimApplication();
        claim.setArticleId(dto.getArticleId());
        claim.setApplicantId(userId);
        claim.setClaimReason(dto.getClaimReason());
        claim.setProofMaterial(dto.getProofMaterial());
        claim.setApplyState(ApplicationState.PENDING.name());

        claimMapper.insert(claim);
        log.info("认领申请提交成功: claimId={}, articleId={}, applicantId={}",
                 claim.getId(), dto.getArticleId(), userId);

        // 6. 通知物品发布者
        messageService.sendMessage(
                article.getPublisherId(),
                "CLAIM_APPLY",
                "有新的认领申请",
                "您的物品「" + article.getTitle() + "」收到了新的认领申请，请耐心等待管理员审核。",
                claim.getId()
        );

        return claim;
    }

    @Override
    public PageView<ClaimApplication> listMyApplications(Long userId, int page, int size) {
        int offset = (page - 1) * size;
        List<ClaimApplication> claims = claimMapper.selectMyApplications(userId, offset, size);
        long total = claimMapper.countMyApplications(userId);
        return PageView.of(claims, total, page, size);
    }

    @Override
    public PageView<ClaimApplication> listPending(int page, int size) {
        int offset = (page - 1) * size;
        List<ClaimApplication> claims = claimMapper.selectPendingList(offset, size);
        long total = claimMapper.countPending();
        return PageView.of(claims, total, page, size);
    }

    /**
     * 审核通过 — 核心事务方法
     *
     * 在同一个事务中完成：
     * 1. 更新认领申请状态为APPROVED
     * 2. 更新物品状态为CLAIMED，记录认领者
     * 3. 发送通知给申请人
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long claimId, Long reviewerId, String comment) {
        // 1. 查询认领申请
        ClaimApplication claim = claimMapper.selectById(claimId);
        if (claim == null) {
            throw new AppException("认领申请不存在");
        }
        if (!ApplicationState.PENDING.name().equals(claim.getApplyState())) {
            throw new AppException("该申请已处理，请勿重复操作");
        }

        // 2. 查询物品，确保物品仍在待认领状态
        LostArticle article = articleMapper.selectById(claim.getArticleId());
        if (article == null || !ArticleState.PENDING.name().equals(article.getArticleState())) {
            throw new AppException("关联物品状态已变更，无法批准");
        }

        // 3. 更新认领申请状态
        claimMapper.updateReview(claimId, ApplicationState.APPROVED.name(),
                                  reviewerId, comment);

        // 4. 更新物品状态为已认领，记录认领者
        articleMapper.updateState(claim.getArticleId(), ArticleState.CLAIMED.name(),
                                   claim.getApplicantId());

        log.info("认领审核通过: claimId={}, articleId={}, reviewerId={}",
                 claimId, claim.getArticleId(), reviewerId);

        // 4.5 信誉分：认领人+5，发布者+2
        userMapper.addReputation(claim.getApplicantId(), 5);
        userMapper.addReputation(article.getPublisherId(), 2);

        // 5. 通知认领申请人
        messageService.sendMessage(
                claim.getApplicantId(),
                "CLAIM_APPROVED",
                "认领申请已通过",
                "您对物品「" + article.getTitle() + "」的认领申请已通过审核，请联系发布者领取物品。",
                claimId
        );

        // 6. 通知物品发布者
        messageService.sendMessage(
                article.getPublisherId(),
                "CLAIM_APPROVED",
                "您的物品已被认领",
                "您的物品「" + article.getTitle() + "」的认领申请已通过管理员审核，请主动联系认领者交接物品。",
                claimId
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long claimId, Long reviewerId, String comment) {
        ClaimApplication claim = claimMapper.selectById(claimId);
        if (claim == null) {
            throw new AppException("认领申请不存在");
        }
        if (!ApplicationState.PENDING.name().equals(claim.getApplyState())) {
            throw new AppException("该申请已处理，请勿重复操作");
        }

        // 更新认领申请状态为驳回
        claimMapper.updateReview(claimId, ApplicationState.REJECTED.name(),
                                  reviewerId, comment);

        log.info("认领申请被驳回: claimId={}, reviewerId={}", claimId, reviewerId);

        // 通知申请人
        LostArticle article = articleMapper.selectById(claim.getArticleId());
        String articleTitle = article != null ? article.getTitle() : "未知物品";
        messageService.sendMessage(
                claim.getApplicantId(),
                "CLAIM_REJECTED",
                "认领申请未通过",
                "您对物品「" + articleTitle + "」的认领申请未通过审核。"
                + (comment != null && !comment.isBlank() ? " 原因：" + comment : ""),
                claimId
        );
    }

    @Override
    public PageView<ClaimApplication> listClaimsToMe(Long userId, int page, int size) {
        int offset = (page - 1) * size;
        List<ClaimApplication> claims = claimMapper.selectClaimsToMe(userId, offset, size);
        long total = claimMapper.countClaimsToMe(userId);
        return PageView.of(claims, total, page, size);
    }

    /**
     * 物主自主批准认领 — 无需管理员介入
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ownerApprove(Long claimId, Long ownerId) {
        ClaimApplication claim = claimMapper.selectById(claimId);
        if (claim == null) {
            throw new AppException("认领申请不存在");
        }
        if (!ApplicationState.PENDING.name().equals(claim.getApplyState())) {
            throw new AppException("该申请已处理");
        }

        // 验证该认领确实属于当前物主的物品
        LostArticle article = articleMapper.selectById(claim.getArticleId());
        if (article == null || !article.getPublisherId().equals(ownerId)) {
            throw new AppException(403, "无权处理此认领申请");
        }
        if (!ArticleState.PENDING.name().equals(article.getArticleState())) {
            throw new AppException("物品已被认领或已过期");
        }

        // 更新认领状态
        claimMapper.updateReview(claimId, ApplicationState.APPROVED.name(),
                                  ownerId, "物主确认归还");
        // 更新物品状态
        articleMapper.updateState(claim.getArticleId(), ArticleState.CLAIMED.name(),
                                   claim.getApplicantId());

        log.info("物主批准认领: claimId={}, articleId={}, ownerId={}",
                 claimId, claim.getArticleId(), ownerId);

        // 信誉分：认领人+5，物主+2
        userMapper.addReputation(claim.getApplicantId(), 5);
        userMapper.addReputation(article.getPublisherId(), 2);

        // 通知认领人
        messageService.sendMessage(claim.getApplicantId(), "CLAIM_APPROVED",
                "认领申请已通过",
                "您对物品「" + article.getTitle() + "」的认领已由物主确认，请联系物主领取物品。",
                claimId);
    }

    /**
     * 物主驳回认领
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ownerReject(Long claimId, Long ownerId, String comment) {
        ClaimApplication claim = claimMapper.selectById(claimId);
        if (claim == null) {
            throw new AppException("认领申请不存在");
        }
        if (!ApplicationState.PENDING.name().equals(claim.getApplyState())) {
            throw new AppException("该申请已处理");
        }

        LostArticle article = articleMapper.selectById(claim.getArticleId());
        if (article == null || !article.getPublisherId().equals(ownerId)) {
            throw new AppException(403, "无权处理此认领申请");
        }

        claimMapper.updateReview(claimId, ApplicationState.REJECTED.name(),
                                  ownerId, comment != null ? comment : "");

        log.info("物主驳回认领: claimId={}, ownerId={}", claimId, ownerId);

        messageService.sendMessage(claim.getApplicantId(), "CLAIM_REJECTED",
                "认领申请已被拒绝",
                "您对物品「" + article.getTitle() + "」的认领申请被物主拒绝。"
                + (comment != null && !comment.isBlank() ? " 原因：" + comment : ""),
                claimId);
    }
}
