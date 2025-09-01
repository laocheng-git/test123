package com.ruoyi.common.exception;

/**
 * 参数校验异常
 */
public class ValidateParamException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    // 错误代码
    private int code;
    // 错误信息
    private String message;

    public ValidateParamException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public ValidateParamException(String message) {
        super(message);
        this.code = 400;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
