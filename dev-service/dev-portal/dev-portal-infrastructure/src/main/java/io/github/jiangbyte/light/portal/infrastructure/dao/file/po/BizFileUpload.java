package io.github.jiangbyte.light.portal.infrastructure.dao.file.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 门户文件上传会话（表 biz_file_upload），记录分片上传生命周期。
 */
@Data
@TableName("biz_file_upload")
@Schema(description = "门户文件上传会话（表 biz_file_upload），记录分片上传生命周期")
public class BizFileUpload {

    /**
     * 会话状态：0上传中
     */
    public static final int STATUS_UPLOADING = 0;

    /**
     * 会话状态：1已完成
     */
    public static final int STATUS_COMPLETED = 1;

    /**
     * 会话状态：2已中止
     */
    public static final int STATUS_ABORTED = 2;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    /**
     * 存储层上传会话ID
     */
    @Schema(description = "存储层上传会话ID")
    private String uploadId;

    /**
     * 对象存储键
     */
    @Schema(description = "对象存储键")
    private String objectKey;

    /**
     * 原始文件名（已清洗）
     */
    @Schema(description = "原始文件名（已清洗）")
    private String originalName;

    /**
     * Content-Type
     */
    @Schema(description = "Content-Type")
    private String contentType;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型")
    private String bizType;

    /**
     * 业务关联ID
     */
    @Schema(description = "业务关联ID；JSON 为数字字符串")
    private Long bizId;

    /**
     * 0上传中 1已完成 2已中止
     */
    @Schema(description = "0上传中 1已完成 2已中止；JSON 为数字字符串")
    private Integer status;

    /**
     * 会话过期时间
     */
    @Schema(description = "会话过期时间")
    private LocalDateTime expireAt;

    /**
     * 创建人（biz_user）
     */
    @Schema(description = "创建人（biz_user）；JSON 为数字字符串")
    private Long createdBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    /** 逻辑删除标记：0未删除 1已删除。当前未启用逻辑删除，删除仍为物理删除。 */
    @Schema(description = "逻辑删除标记：0未删除 1已删除；JSON 为数字字符串")
    private Integer deleted;
}
