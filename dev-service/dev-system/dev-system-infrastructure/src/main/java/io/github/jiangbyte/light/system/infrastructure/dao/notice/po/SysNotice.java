package io.github.jiangbyte.light.system.infrastructure.dao.notice.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 通知公告表 sys_notice。
 */
@Data
@TableName("sys_notice")
@Schema(description = "通知公告表 sys_notice")
public class SysNotice {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "title")
    private String title;
    @Schema(description = "content")
    private String content;

    /**
     * 类型：1通知 2公告
     */
    @Schema(description = "类型：1通知 2公告；JSON 为数字字符串")
    private Integer type;

    /**
     * 状态：0草稿 1已发布
     */
    @Schema(description = "状态：0草稿 1已发布；JSON 为数字字符串")
    private Integer status;

    /**
     * 端侧：admin|portal
     */
    @Schema(description = "端侧：admin|portal")
    private String side;

    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
    @Schema(description = "publishAt")
    private LocalDateTime publishAt;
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
