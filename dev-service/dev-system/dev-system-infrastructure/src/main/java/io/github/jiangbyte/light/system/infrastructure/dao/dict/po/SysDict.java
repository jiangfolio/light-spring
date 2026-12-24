package io.github.jiangbyte.light.system.infrastructure.dao.dict.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 系统字典表 sys_dict（类型与项同表：parent_id=0 为类型，否则为项）。
 */
@Data
@TableName("sys_dict")
@Schema(description = "系统字典表 sys_dict（类型与项同表：parent_id=0 为类型，否则为项）")
public class SysDict {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    /**
     * 父ID：0为字典类型，否则为类型ID
     */
    @Schema(description = "父ID：0为字典类型，否则为类型ID；JSON 为数字字符串")
    private Long parentId;

    /**
     * 字典编码；类型唯一，项冗余父编码
     */
    @Schema(description = "字典编码；类型唯一，项冗余父编码")
    private String dictCode;

    @Schema(description = "label")
    private String label;

    /**
     * 类型固定空串；项取值
     */
    @Schema(description = "类型固定空串；项取值")
    private String value;

    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
    @Schema(description = "remark")
    private String remark;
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
