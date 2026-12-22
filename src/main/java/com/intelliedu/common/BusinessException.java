package com.intelliedu.common;

/**
 * 业务异常：Service 校验失败时抛出，由全局异常处理器转换为 {code, message}。
 */
public class BusinessException extends RuntimeException {

    private final int status;

    public BusinessException(String message) {
        this(400, message);
    }

    public BusinessException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
