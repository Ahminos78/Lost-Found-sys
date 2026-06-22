package com.whut.lostfoundsys.common.exception;

/**
 * 业务异常
 * 用于表示可预期的业务逻辑错误（如重复发布、状态不允许变更等）
 * 由全局异常处理器捕获并返回友好的错误提示给前端
 */
public class AppException extends RuntimeException {

    /** 业务错误码 */
    private final int code;

    public AppException(String message) {
        super(message);
        this.code = 400;
    }

    public AppException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
