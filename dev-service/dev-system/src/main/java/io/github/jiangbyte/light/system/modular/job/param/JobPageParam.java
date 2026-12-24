package io.github.jiangbyte.light.system.modular.job.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 定时任务分页查询。
 */
@Data
@Schema(description = "定时任务分页查询")
public class JobPageParam {

    @Schema(description = "业务码")
    private String code;
    @Schema(description = "name")
    private String name;
    @Schema(description = "jobStatus")
    private String jobStatus;
}
