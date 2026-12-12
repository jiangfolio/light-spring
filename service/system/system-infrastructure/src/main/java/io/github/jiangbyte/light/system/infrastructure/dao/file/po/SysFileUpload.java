package io.github.jiangbyte.light.system.infrastructure.dao.file.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 系统文件上传会话（表 sys_file_upload）。
 */
@Data
@TableName("sys_file_upload")
public class SysFileUpload {

    public static final int STATUS_UPLOADING = 0;
    public static final int STATUS_COMPLETED = 1;
    public static final int STATUS_ABORTED = 2;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String uploadId;
    private String objectKey;
    private String originalName;
    private String contentType;
    private String bizType;
    private Long bizId;
    private Integer status;
    private LocalDateTime expireAt;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
