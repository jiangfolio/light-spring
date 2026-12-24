package io.github.jiangbyte.light.system.infrastructure.dao.resource.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@TableName("sys_resources")
@Schema(description = "SysResource")
public class SysResource {
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "parentId；JSON 为数字字符串")
    private Long parentId;
    @Schema(description = "name")
    private String name;
    @Schema(description = "type")
    private String type;
    @Schema(description = "permCode")
    private String permCode;
    @Schema(description = "path")
    private String path;
    @Schema(description = "componentPath")
    private String componentPath;
    @Schema(description = "redirect")
    private String redirect;
    @Schema(description = "routeName")
    private String routeName;
    @Schema(description = "icon")
    private String icon;
    @Schema(description = "hidden；JSON 为数字字符串")
    private Integer hidden;
    @Schema(description = "keepAlive；JSON 为数字字符串")
    private Integer keepAlive;
    @Schema(description = "affix；JSON 为数字字符串")
    private Integer affix;
    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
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
