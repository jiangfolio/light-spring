package io.github.jiangbyte.light.system.infrastructure.dao.job.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 定时任务表 sys_job。
 */
@Data
@TableName("sys_job")
@Schema(description = "定时任务表 sys_job")
public class SysJob {

    @TableId(type = IdType.AUTO)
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

    /** 逻辑删除标记：0未删除 1已删除。当前未启用逻辑删除，删除仍为物理删除。 */
    @Schema(description = "逻辑删除标记：0未删除 1已删除；JSON 为数字字符串")
    private Integer deleted;
}
