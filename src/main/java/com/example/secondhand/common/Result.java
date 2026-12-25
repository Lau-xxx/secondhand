package com.example.secondhand.common;

import lombok.Data;

/**
 * 统一响应体
 */
@Data
public class Result<T> {

    /** 200 成功，其余为错误码（401 未登录、400 参数错误、500 系统错误） */
    private Integer code;

    private String msg;

    private T data;

    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.msg = "success";
        r.data = data;
        return r;
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> error(Integer code, String msg) {
        Result<T> r = new Result<>();
        r.code = code;
        r.msg = msg;
        return r;
    }

    public static <T> Result<T> error(String msg) {
        Result<T> r = new Result<>();
        r.msg = msg;
        return r;
    }
}
