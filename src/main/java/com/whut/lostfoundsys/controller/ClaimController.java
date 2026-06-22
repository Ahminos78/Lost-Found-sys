package com.whut.lostfoundsys.controller;

import com.whut.lostfoundsys.common.result.ApiResult;
import com.whut.lostfoundsys.common.result.PageView;
import com.whut.lostfoundsys.model.dto.ClaimSubmitDTO;
import com.whut.lostfoundsys.model.entity.ClaimApplication;
import com.whut.lostfoundsys.security.UserContext;
import com.whut.lostfoundsys.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 认领控制器（用户操作）
 */
@RestController
@RequestMapping("/api/applications")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    /**
     * 提交认领申请（需登录）
     */
    @PostMapping
    public ApiResult<Void> apply(@Valid @RequestBody ClaimSubmitDTO dto) {
        claimService.apply(UserContext.currentUserId(), dto);
        return ApiResult.ok();
    }

    /**
     * 我的认领记录
     */
    @GetMapping("/my")
    public ApiResult<PageView<ClaimApplication>> myApplications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageView<ClaimApplication> pageView = claimService.listMyApplications(
                UserContext.currentUserId(), page, size);
        return ApiResult.ok(pageView);
    }

    /**
     * 物主：查看自己物品收到的认领申请
     */
    @GetMapping("/to-me")
    public ApiResult<PageView<ClaimApplication>> claimsToMe(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageView<ClaimApplication> pageView = claimService.listClaimsToMe(
                UserContext.currentUserId(), page, size);
        return ApiResult.ok(pageView);
    }

    /**
     * 物主：批准认领
     */
    @PutMapping("/{id}/owner-approve")
    public ApiResult<Void> ownerApprove(@PathVariable Long id) {
        claimService.ownerApprove(id, UserContext.currentUserId());
        return ApiResult.ok();
    }

    /**
     * 物主：驳回认领
     */
    @PutMapping("/{id}/owner-reject")
    public ApiResult<Void> ownerReject(@PathVariable Long id,
                                        @RequestParam(required = false) String comment) {
        claimService.ownerReject(id, UserContext.currentUserId(), comment);
        return ApiResult.ok();
    }
}
