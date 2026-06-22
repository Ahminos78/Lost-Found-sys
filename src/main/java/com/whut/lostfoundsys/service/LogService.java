package com.whut.lostfoundsys.service;

/**
 * 操作日志业务接口
 */
public interface LogService {

    /** 记录操作日志 */
    void record(Long operatorId, String actionType, String entityType,
                Long entityId, String summary, String ip);
}
