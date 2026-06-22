package com.whut.lostfoundsys.service.impl;

import com.whut.lostfoundsys.common.result.PageView;
import com.whut.lostfoundsys.mapper.MessageMapper;
import com.whut.lostfoundsys.model.entity.SysMessage;
import com.whut.lostfoundsys.service.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 消息业务实现
 */
@Service
public class MessageServiceImpl implements MessageService {

    private static final Logger log = LoggerFactory.getLogger(MessageServiceImpl.class);

    private final MessageMapper messageMapper;

    public MessageServiceImpl(MessageMapper messageMapper) {
        this.messageMapper = messageMapper;
    }

    @Override
    public PageView<SysMessage> listMessages(Long userId, int page, int size) {
        int offset = (page - 1) * size;
        List<SysMessage> messages = messageMapper.selectByUser(userId, offset, size);
        // 消息列表不需要总数分页（用简单的加载更多）
        long total = messageMapper.countUnread(userId); // 简化处理
        return PageView.of(messages, total, page, size);
    }

    @Override
    public int getUnreadCount(Long userId) {
        return messageMapper.countUnread(userId);
    }

    @Override
    public void markRead(Long id) {
        messageMapper.markAsRead(id);
    }

    @Override
    public void markAllRead(Long userId) {
        messageMapper.markAllAsRead(userId);
    }

    /**
     * 发送系统消息（内部服务调用）
     */
    @Override
    public void sendMessage(Long recipientId, String type, String title,
                            String body, Long bizRef) {
        SysMessage msg = new SysMessage();
        msg.setRecipientId(recipientId);
        msg.setMsgType(type);
        msg.setMsgTitle(title);
        msg.setMsgBody(body);
        msg.setBizReference(bizRef);
        messageMapper.insert(msg);
        log.debug("系统消息已发送: recipientId={}, type={}, title={}", recipientId, type, title);
    }
}
