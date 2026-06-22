package com.whut.lostfoundsys.common.exception;

/**
 * 认证异常
 * 用于表示未登录或Token无效的情况
 * 由全局异常处理器捕获并返回401状态码
 */
public class AuthException extends RuntimeException {

    public AuthException(String message) {
        super(message);
    }

    public AuthException() {
        super("请先登录后再操作");
    }
}
