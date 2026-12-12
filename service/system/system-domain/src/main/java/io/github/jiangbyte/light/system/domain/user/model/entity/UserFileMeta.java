package io.github.jiangbyte.light.system.domain.user.model.entity;

import lombok.Data;

/**
 * 用户侧文件元数据只读视图（用于头像归属/类型校验）。
 */
@Data
public class UserFileMeta {
    private Long id;
    private String objectKey;
    private String originalName;
    private String contentType;
    private String bizType;
    private Long createdBy;
}
