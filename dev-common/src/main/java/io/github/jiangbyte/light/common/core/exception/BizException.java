package io.github.jiangbyte.light.common.core.exception;

import lombok.Getter;

/**
 * 可预期业务异常，映射为包络中的业务错误码。
 */
@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public static BizException of(int code, String message) {
        return new BizException(code, message);
    }

    public static BizException badRequest(String message) {
        return new BizException(400, message);
    }

    public static BizException unauthorized(String message) {
        return new BizException(401, message);
    }

    public static BizException forbidden(String message) {
        return new BizException(403, message);
    }

    public static BizException system(String message) {
        return new BizException(-1, message);
    }
}
