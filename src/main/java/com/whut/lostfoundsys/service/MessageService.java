package com.whut.lostfoundsys.service;

import com.whut.lostfoundsys.common.result.PageView;
import com.whut.lostfoundsys.model.entity.SysMessage;

/**
 * 消息业务接口
 */
public interface MessageService {

    /** 分页查询用户消息 */
    PageView<SysMessage> listMessages(Long userId, int page, int size);

    /** 获取未读消息数 */
    int getUnreadCount(Long userId);

    /** 标记单条已读 */
    void markRead(Long id);

    /** 标记全部已读 */
    void markAllRead(Long userId);

    /** 发送系统消息（内部调用） */
    void sendMessage(Long recipientId, String type, String title, String body, Long bizRef);
}
