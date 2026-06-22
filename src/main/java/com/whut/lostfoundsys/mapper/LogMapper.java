package com.whut.lostfoundsys.mapper;

import com.whut.lostfoundsys.model.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志Mapper
 */
@Mapper
public interface LogMapper {

    /** 插入操作日志 */
    int insert(OperationLog log);
}
