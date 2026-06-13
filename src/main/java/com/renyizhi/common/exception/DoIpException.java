package com.renyizhi.common.exception;

/**
 * DoIP协议处理基础异常类
 */
public class DoIpException extends Exception {

    private final DoIpErrorCode errorCode;

    public DoIpException(DoIpErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public DoIpException(DoIpErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public DoIpException(DoIpErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public DoIpException(DoIpErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
    }

    public DoIpErrorCode getErrorCode() {
        return errorCode;
    }
}
