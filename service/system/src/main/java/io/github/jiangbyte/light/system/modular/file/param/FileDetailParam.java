package io.github.jiangbyte.light.system.modular.file.param;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端文件详情查询。
 */
@Data
public class FileDetailParam {
    @NotNull(message = "id 不能为空")
    private Long id;

    private String source;
}