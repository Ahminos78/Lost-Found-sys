package com.whut.lostfoundsys.controller;

import com.whut.lostfoundsys.common.result.ApiResult;
import com.whut.lostfoundsys.common.result.PageView;
import com.whut.lostfoundsys.mapper.ReportMapper;
import com.whut.lostfoundsys.mapper.UserMapper;
import com.whut.lostfoundsys.model.entity.Report;
import com.whut.lostfoundsys.security.UserContext;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReportController {

    private final ReportMapper reportMapper;
    private final UserMapper userMapper;

    public ReportController(ReportMapper reportMapper, UserMapper userMapper) {
        this.reportMapper = reportMapper;
        this.userMapper = userMapper;
    }

    /** 用户举报 */
    @PostMapping("/reports")
    public ApiResult<Void> report(@RequestBody Report report) {
        report.setReporterId(UserContext.currentUserId());
        reportMapper.insert(report);
        return ApiResult.ok();
    }

    /** 管理员：待处理举报 */
    @GetMapping("/admin/reports")
    public ApiResult<PageView<Report>> listPending(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        int offset = (page - 1) * size;
        List<Report> list = reportMapper.selectPending(offset, size);
        long total = reportMapper.countPending();
        return ApiResult.ok(PageView.of(list, total, page, size));
    }

    /** 管理员：处理举报 */
    @PutMapping("/admin/reports/{id}/handle")
    public ApiResult<Void> handle(@PathVariable Long id,
                                   @RequestParam String status,
                                   @RequestParam(required = false) String comment,
                                   @RequestParam(required = false, defaultValue = "0") int penalty) {
        reportMapper.handleReport(id, status, UserContext.currentUserId(), comment);
        // 接受举报 → 扣被举报者信誉分
        if ("ACCEPTED".equals(status) && penalty > 0) {
            Report report = reportMapper.selectById(id);
            if (report != null) {
                userMapper.addReputation(report.getTargetId(), -penalty);
            }
        }
        return ApiResult.ok();
    }
}
