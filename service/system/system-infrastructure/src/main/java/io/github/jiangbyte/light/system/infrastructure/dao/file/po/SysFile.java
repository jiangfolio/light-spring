package io.github.jiangbyte.light.system.infrastructure.dao.file.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

@Data
@TableName("sys_file")
public class SysFile {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String objectKey;
    private String originalName;
    private String contentType;
    private Long sizeBytes;
    private String merkleSha256;
    private Integer chunkCount;
    private String provider;
    private String accessMode;
    private String bizType;
    private Long bizId;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
