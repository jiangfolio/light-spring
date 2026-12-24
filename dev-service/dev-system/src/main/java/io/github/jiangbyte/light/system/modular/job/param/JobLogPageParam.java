package io.github.jiangbyte.light.system.modular.job.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 定时任务执行记录分页查询。
 */
@Data
@Schema(description = "定时任务执行记录分页查询")
public class JobLogPageParam {

    @Schema(description = "jobId；JSON 为数字字符串")
    private Long jobId;
    @Schema(description = "triggerType")
    private String triggerType;
    @Schema(description = "runStatus")
    private String runStatus;
}
