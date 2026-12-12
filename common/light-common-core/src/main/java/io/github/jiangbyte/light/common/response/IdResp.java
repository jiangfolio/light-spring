package io.github.jiangbyte.light.common.response;

/**
 * 通用 ID 响应（数字字符串，与契约一致）。
 */
public record IdResp(String id) {

    /**
     * 由 long 主键构造。
     */
    public static IdResp of(long id) {
        return new IdResp(String.valueOf(id));
    }

    /**
     * 由已是数字字符串的主键构造。
     */
    public static IdResp of(String id) {
        return new IdResp(id);
    }
}
