package io.github.jiangbyte.light.system.modular.job.result;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 已注册任务执行器选项。
 */
@Data
@Schema(description = "已注册任务执行器选项")
public class JobHandlerOptionResult {

    /**
     * 执行器编码。
     */
    @Schema(description = "执行器编码")
    private String handlerCode;
}
