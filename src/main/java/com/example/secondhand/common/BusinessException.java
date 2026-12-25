package com.example.secondhand.common;

import lombok.Getter;

/**
 * 业务异常：登录失败、用户禁用等业务逻辑错误统一抛这个
 */
@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;

//    /** 构造器1：只传错误信息，默认错误码500 */
//    public BusinessException(String message) {
//        super(message);
//        this.code = 500;
//    }

    /** 构造器2：自定义错误码 + 错误信息 */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

}
