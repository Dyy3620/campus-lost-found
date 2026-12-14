package com.campus.lostfound.exception;

/**
 * 业务异常：用于把"用户不存在""没有权限"等可预期的错误转成友好的页面提示。
 */
public class BizException extends RuntimeException {

    public BizException(String message) {
        super(message);
    }
}
