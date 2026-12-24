package io.github.jiangbyte.light.system.infrastructure.dao.file.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 门户文件元数据（表 biz_file，管理端只读/删）。
 */
@Data
@TableName("biz_file")
@Schema(description = "门户文件元数据（表 biz_file，管理端只读/删）")
public class BizFile {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "objectKey")
    private String objectKey;
    @Schema(description = "originalName")
    private String originalName;
    @Schema(description = "contentType")
    private String contentType;
    @Schema(description = "sizeBytes；JSON 为数字字符串")
    private Long sizeBytes;
    @Schema(description = "merkleSha256")
    private String merkleSha256;
    @Schema(description = "chunkCount；JSON 为数字字符串")
    private Integer chunkCount;
    @Schema(description = "provider")
    private String provider;
    @Schema(description = "accessMode")
    private String accessMode;
    @Schema(description = "bizType")
    private String bizType;
    @Schema(description = "bizId；JSON 为数字字符串")
    private Long bizId;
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
