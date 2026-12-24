package io.github.jiangbyte.light.system.modular.job.result;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 定时任务执行记录行。
 */
@Data
@Schema(description = "定时任务执行记录行")
public class JobLogResult {

    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "jobId；JSON 为数字字符串")
    private Long jobId;
    @Schema(description = "jobCode")
    private String jobCode;
    @Schema(description = "triggerType")
    private String triggerType;
    @Schema(description = "startAt")
    private LocalDateTime startAt;
    @Schema(description = "endAt")
    private LocalDateTime endAt;
    @Schema(description = "runStatus")
    private String runStatus;
    @Schema(description = "errorMsg")
    private String errorMsg;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
