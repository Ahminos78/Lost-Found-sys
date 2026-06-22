package com.whut.lostfoundsys.controller.admin;

import com.whut.lostfoundsys.common.result.ApiResult;
import com.whut.lostfoundsys.common.result.PageView;
import com.whut.lostfoundsys.mapper.ArticleMapper;
import com.whut.lostfoundsys.mapper.ClaimMapper;
import com.whut.lostfoundsys.mapper.UserMapper;
import com.whut.lostfoundsys.model.dto.ReviewDecision;
import com.whut.lostfoundsys.model.entity.ClaimApplication;
import com.whut.lostfoundsys.model.entity.LostArticle;
import com.whut.lostfoundsys.security.UserContext;
import com.whut.lostfoundsys.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/claims")
public class AdminClaimController {

    private final ClaimService claimService;
    private final ClaimMapper claimMapper;
    private final ArticleMapper articleMapper;
    private final UserMapper userMapper;

    public AdminClaimController(ClaimService claimService, ClaimMapper claimMapper,
                                ArticleMapper articleMapper, UserMapper userMapper) {
        this.claimService = claimService;
        this.claimMapper = claimMapper;
        this.articleMapper = articleMapper;
        this.userMapper = userMapper;
    }

    /** 待审核列表（仅PENDING） */
    @GetMapping("/pending")
    public ApiResult<PageView<ClaimApplication>> pending(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResult.ok(claimService.listPending(page, size));
    }

    /** 全部认领列表（可按状态筛选） */
    @GetMapping("/all")
    public ApiResult<PageView<ClaimApplication>> all(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        int offset = (page - 1) * size;
        List<ClaimApplication> list = claimMapper.selectAllList(status, offset, size);
        long total = claimMapper.countAllList(status);
        return ApiResult.ok(PageView.of(list, total, page, size));
    }

    /** 审核操作（批准/驳回） */
    @PutMapping("/{id}/review")
    public ApiResult<Void> review(@PathVariable Long id,
                                   @Valid @RequestBody ReviewDecision decision) {
        if ("APPROVED".equals(decision.getDecision())) {
            claimService.approve(id, UserContext.currentUserId(), decision.getComment());
            return ApiResult.ok();
        } else if ("REJECTED".equals(decision.getDecision())) {
            claimService.reject(id, UserContext.currentUserId(), decision.getComment());
            return ApiResult.ok();
        }
        return ApiResult.badRequest("审核决定无效");
    }

    /**
     * 管理员评价认领（认可/不认可）→ 影响信誉分
     *
     * 规则：
     * - APPROVED 的认领：认可 → 物主+2 / 不认可 → 物主-2
     * - REJECTED 的认领：认可 → 申请人-2（驳回正确） / 不认可 → 申请人+2（驳回有误）
     * - PENDING  的认领：认可 → 物主+2 / 不认可 → 物主-2
     */
    @PutMapping("/{id}/endorse")
    public ApiResult<Void> endorse(@PathVariable Long id,
                                    @RequestParam int endorsed) {
        ClaimApplication claim = claimMapper.selectById(id);
        if (claim == null) return ApiResult.notFound("认领不存在");

        claimMapper.updateEndorsed(id, endorsed);
        LostArticle article = articleMapper.selectById(claim.getArticleId());
        Long publisherId = article != null ? article.getPublisherId() : null;

        if (endorsed == 1) {
            // 认可
            if ("REJECTED".equals(claim.getApplyState())) {
                // 驳回正确 → 扣申请人信誉
                userMapper.addReputation(claim.getApplicantId(), -5);
            } else if (publisherId != null) {
                // APPROVED/PENDING → 加物主信誉
                userMapper.addReputation(publisherId, 2);
            }
        } else {
            // 不认可
            if ("REJECTED".equals(claim.getApplyState())) {
                // 驳回有误 → 加申请人信誉
                userMapper.addReputation(claim.getApplicantId(), 5);
            } else if (publisherId != null) {
                // APPROVED/PENDING → 扣物主信誉
                userMapper.addReputation(publisherId, -2);
            }
        }

        return ApiResult.ok();
    }
}
