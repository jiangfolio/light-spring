package io.github.jiangbyte.light.portal.infrastructure.dao.config.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 表 sys_config：系统动态配置（与 system 服务共用）。
 */
@Data
@TableName("sys_config")
@Schema(description = "表 sys_config：系统动态配置（与 system 服务共用）")
public class SysConfig {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "configKey")
    private String configKey;
    @Schema(description = "configValue")
    private String configValue;
    @Schema(description = "valueType")
    private String valueType;
    @Schema(description = "groupName")
    private String groupName;
    @Schema(description = "remark")
    private String remark;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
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
