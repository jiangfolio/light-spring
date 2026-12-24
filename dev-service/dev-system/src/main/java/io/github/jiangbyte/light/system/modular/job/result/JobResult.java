package io.github.jiangbyte.light.system.modular.job.result;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 定时任务行。
 */
@Data
@Schema(description = "定时任务行")
public class JobResult {

    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "业务码")
    private String code;
    @Schema(description = "name")
    private String name;
    @Schema(description = "handlerCode")
    private String handlerCode;
    @Schema(description = "cronExpression")
    private String cronExpression;
    @Schema(description = "jobStatus")
    private String jobStatus;
    @Schema(description = "extJson")
    private String extJson;
    @Schema(description = "创建人；JSON 为数字字符串")
    private Long createdBy;
    @Schema(description = "更新人；JSON 为数字字符串")
    private Long updatedBy;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
