package io.github.jiangbyte.light.portal.infrastructure.dao.file.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 门户文件元数据（表 biz_file），对象完成分片合并后落库。
 */
@Data
@TableName("biz_file")
public class BizFile {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 对象存储键（非URL）
     */
    private String objectKey;

    /**
     * 原始文件名（已清洗）
     */
    private String originalName;

    /**
     * Content-Type
     */
    private String contentType;

    /**
     * 对象大小（字节）
     */
    private Long sizeBytes;

    /**
     * 分片 Merkle SHA-256
     */
    private String merkleSha256;

    /**
     * 分片数
     */
    private Integer chunkCount;

    /**
     * 存储驱动快照：local|s3
     */
    private String provider;

    /**
     * 访问模式快照：private|public
     */
    private String accessMode;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 业务关联ID
     */
    private Long bizId;

    /**
     * 创建人（biz_user）
     */
    private Long createdBy;

    /**
     * 更新人
     */
    private Long updatedBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
