package io.github.jiangbyte.light.system.domain.job.model.entity;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 定时任务执行记录领域实体。
 */
@Data
@Schema(description = "定时任务执行记录领域实体")
public class JobLogEntity {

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

    /** 逻辑删除标记：0未删除 1已删除。当前未启用逻辑删除，删除仍为物理删除。 */
    @Schema(description = "逻辑删除标记：0未删除 1已删除；JSON 为数字字符串")
    private Integer deleted;
}
