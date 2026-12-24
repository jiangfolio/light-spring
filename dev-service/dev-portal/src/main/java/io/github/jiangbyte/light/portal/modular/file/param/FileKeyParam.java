package io.github.jiangbyte.light.portal.modular.file.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 文件对象键查询参数。
 */
@Data
@Schema(description = "文件对象键查询参数")
public class FileKeyParam {
    @Schema(description = "对象键")
    private String key;
}
