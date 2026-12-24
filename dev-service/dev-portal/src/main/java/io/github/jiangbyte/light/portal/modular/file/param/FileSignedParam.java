package io.github.jiangbyte.light.portal.modular.file.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 文件签名访问查询参数。
 */
@Data
@Schema(description = "文件签名访问查询参数")
public class FileSignedParam {
    @Schema(description = "对象键")
    private String key;
    @Schema(description = "过期时间")
    private String expires;
    @Schema(description = "HTTP 方法")
    private String method;
    @Schema(description = "签名")
    private String sig;
}
