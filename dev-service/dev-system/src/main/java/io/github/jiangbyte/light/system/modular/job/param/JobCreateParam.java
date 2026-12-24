package io.github.jiangbyte.light.system.modular.job.param;

import jakarta.validation.constraints.NotBlank;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 定时任务创建入参。
 */
@Data
@Schema(description = "定时任务创建入参")
public class JobCreateParam {

    @NotBlank(message = "任务编码不能为空")
    @Schema(description = "业务码")
    private String code;

    @NotBlank(message = "任务名称不能为空")
    @Schema(description = "name")
    private String name;

    @NotBlank(message = "执行器编码不能为空")
    @Schema(description = "handlerCode")
    private String handlerCode;

    @NotBlank(message = "Cron 表达式不能为空")
    @Schema(description = "cronExpression")
    private String cronExpression;

    @Schema(description = "extJson")
    private String extJson;
}
