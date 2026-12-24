package io.github.jiangbyte.light.system.modular.file.param;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 文件删除入参。
 */
@Data
@Schema(description = "文件删除入参")
public class FileDeleteParam {

    @NotEmpty(message = "ids 不能为空")
    @Schema(description = "主键列表；JSON 为数字字符串")
    private List<Long> ids;
    @Schema(description = "source")
    private String source;
}
