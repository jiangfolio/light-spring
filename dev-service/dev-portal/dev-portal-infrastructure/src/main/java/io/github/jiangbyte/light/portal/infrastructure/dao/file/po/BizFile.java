package io.github.jiangbyte.light.portal.infrastructure.dao.file.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 门户文件元数据（表 biz_file），对象完成分片合并后落库。
 */
@Data
@TableName("biz_file")
@Schema(description = "门户文件元数据（表 biz_file），对象完成分片合并后落库")
public class BizFile {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    /**
     * 对象存储键（非URL）
     */
    @Schema(description = "对象存储键（非URL）")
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
     * 对象大小（字节）
     */
    @Schema(description = "对象大小（字节）；JSON 为数字字符串")
    private Long sizeBytes;

    /**
     * 分片 Merkle SHA-256
     */
    @Schema(description = "分片 Merkle SHA-256")
    private String merkleSha256;

    /**
     * 分片数
     */
    @Schema(description = "分片数；JSON 为数字字符串")
    private Integer chunkCount;

    /**
     * 存储驱动快照：local|s3
     */
    @Schema(description = "存储驱动快照：local|s3")
    private String provider;

    /**
     * 访问模式快照：private|public
     */
    @Schema(description = "访问模式快照：private|public")
    private String accessMode;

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
     * 创建人（biz_user）
     */
    @Schema(description = "创建人（biz_user）；JSON 为数字字符串")
    private Long createdBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人；JSON 为数字字符串")
    private Long updatedBy;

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
