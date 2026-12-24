package io.github.jiangbyte.light.system.infrastructure.dao.file.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 系统文件上传会话（表 sys_file_upload）。
 */
@Data
@TableName("sys_file_upload")
@Schema(description = "系统文件上传会话（表 sys_file_upload）")
public class SysFileUpload {

    public static final int STATUS_UPLOADING = 0;
    public static final int STATUS_COMPLETED = 1;
    public static final int STATUS_ABORTED = 2;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "uploadId")
    private String uploadId;
    @Schema(description = "objectKey")
    private String objectKey;
    @Schema(description = "originalName")
    private String originalName;
    @Schema(description = "contentType")
    private String contentType;
    @Schema(description = "bizType")
    private String bizType;
    @Schema(description = "bizId；JSON 为数字字符串")
    private Long bizId;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
    @Schema(description = "expireAt")
    private LocalDateTime expireAt;
    @Schema(description = "创建人；JSON 为数字字符串")
    private Long createdBy;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    /** 逻辑删除标记：0未删除 1已删除。当前未启用逻辑删除，删除仍为物理删除。 */
    @Schema(description = "逻辑删除标记：0未删除 1已删除；JSON 为数字字符串")
    private Integer deleted;
}
