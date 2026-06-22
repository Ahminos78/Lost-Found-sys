package com.whut.lostfoundsys.service.impl;

import com.whut.lostfoundsys.mapper.LogMapper;
import com.whut.lostfoundsys.model.entity.OperationLog;
import com.whut.lostfoundsys.service.LogService;
import org.springframework.stereotype.Service;

/**
 * 操作日志业务实现
 */
@Service
public class LogServiceImpl implements LogService {

    private final LogMapper logMapper;

    public LogServiceImpl(LogMapper logMapper) {
        this.logMapper = logMapper;
    }

    @Override
    public void record(Long operatorId, String actionType, String entityType,
                       Long entityId, String summary, String ip) {
        OperationLog logEntry = new OperationLog();
        logEntry.setOperatorId(operatorId);
        logEntry.setActionType(actionType);
        logEntry.setEntityType(entityType);
        logEntry.setEntityId(entityId);
        logEntry.setChangeSummary(summary);
        logEntry.setRequestIp(ip);
        logMapper.insert(logEntry);
    }
}
