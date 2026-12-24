package io.github.jiangbyte.light.common.core.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 统一 JSON 响应包络：{code, message, data}；data 恒常驻，无业务载荷时为 null。
 */
@Data
@Schema(description = "统一 JSON 响应包络：{code, message, data}；data 恒常驻，无业务载荷时为 null")
public class Result<T> {

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @Schema(description = "业务码；JSON 为数字字符串")
    private int code;

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @Schema(description = "提示信息")
    private String message;

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @Schema(description = "业务数据")
    private T data;

    public static <T> Result<T> success(T data) {
        Result<T> resp = new Result<>();
        resp.code = 200;
        resp.message = "成功";
        resp.data = data;
        return resp;
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> fail(int code, String message) {
        Result<T> resp = new Result<>();
        resp.code = code;
        resp.message = message;
        resp.data = null;
        return resp;
    }
}
