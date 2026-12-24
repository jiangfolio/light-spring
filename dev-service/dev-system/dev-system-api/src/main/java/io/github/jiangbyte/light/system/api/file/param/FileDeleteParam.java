package io.github.jiangbyte.light.system.api.file.param;

import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 文件删除入参。
 */
@Data
@Schema(description = "文件删除入参")
public class FileDeleteParam {

    @Schema(description = "主键列表；JSON 为数字字符串")
    private List<Long> ids;
    @Schema(description = "source")
    private String source;
}
