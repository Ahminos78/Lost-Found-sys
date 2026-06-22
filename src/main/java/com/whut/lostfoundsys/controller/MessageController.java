package com.whut.lostfoundsys.controller;

import com.whut.lostfoundsys.common.result.ApiResult;
import com.whut.lostfoundsys.common.result.PageView;
import com.whut.lostfoundsys.model.entity.SysMessage;
import com.whut.lostfoundsys.security.UserContext;
import com.whut.lostfoundsys.service.MessageService;
import org.springframework.web.bind.annotation.*;

/**
 * 消息控制器（需登录）
 */
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * 获取消息列表
     */
    @GetMapping
    public ApiResult<PageView<SysMessage>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResult.ok(messageService.listMessages(UserContext.currentUserId(), page, size));
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread-count")
    public ApiResult<Integer> unreadCount() {
        return ApiResult.ok(messageService.getUnreadCount(UserContext.currentUserId()));
    }

    /**
     * 标记单条已读
     */
    @PutMapping("/{id}/read")
    public ApiResult<Void> markRead(@PathVariable Long id) {
        messageService.markRead(id);
        return ApiResult.ok();
    }

    /**
     * 全部标为已读
     */
    @PutMapping("/read-all")
    public ApiResult<Void> markAllRead() {
        messageService.markAllRead(UserContext.currentUserId());
        return ApiResult.ok();
    }
}
