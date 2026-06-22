package com.whut.lostfoundsys.mapper;

import com.whut.lostfoundsys.model.entity.SysMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 消息Mapper
 */
@Mapper
public interface MessageMapper {

    /** 插入消息 */
    int insert(SysMessage message);

    /** 分页查询用户消息 */
    List<SysMessage> selectByUser(@Param("userId") Long userId,
                                   @Param("offset") int offset,
                                   @Param("size") int size);

    /** 统计未读数量 */
    int countUnread(@Param("userId") Long userId);

    /** 标记单条已读 */
    int markAsRead(@Param("id") Long id);

    /** 标记全部已读 */
    int markAllAsRead(@Param("userId") Long userId);
}
