package com.whut.lostfoundsys.common.result;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

/**
 * 统一API响应结果包装类
 * 所有Controller接口统一使用此类返回数据
 */
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResult<T> {

    /** 状态码：200成功，其他为业务错误码 */
    private final int code;

    /** 提示信息 */
    private final String message;

    /** 响应数据体 */
    private final T data;

    /** 时间戳 */
    private final long timestamp;

    private ApiResult(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    // ---- 成功响应 ----

    public static <T> ApiResult<T> ok() {
        return new ApiResult<>(200, "操作成功", null);
    }

    public static <T> ApiResult<T> ok(T data) {
        return new ApiResult<>(200, "操作成功", data);
    }

    public static <T> ApiResult<T> ok(String message, T data) {
        return new ApiResult<>(200, message, data);
    }

    // ---- 失败响应 ----

    public static <T> ApiResult<T> fail(int code, String message) {
        return new ApiResult<>(code, message, null);
    }

    public static <T> ApiResult<T> fail(String message) {
        return new ApiResult<>(500, message, null);
    }

    // ---- 常用快捷方法 ----

    public static <T> ApiResult<T> badRequest(String message) {
        return fail(400, message);
    }

    public static <T> ApiResult<T> unauthorized(String message) {
        return fail(401, message);
    }

    public static <T> ApiResult<T> forbidden(String message) {
        return fail(403, message);
    }

    public static <T> ApiResult<T> notFound(String message) {
        return fail(404, message);
    }
}
