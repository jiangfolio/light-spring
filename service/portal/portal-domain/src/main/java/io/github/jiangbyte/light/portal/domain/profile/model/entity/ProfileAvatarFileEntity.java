package io.github.jiangbyte.light.portal.domain.profile.model.entity;

import lombok.Data;

/**
 * 头像文件元数据领域实体（biz_file 的子集）。
 */
@Data
public class ProfileAvatarFileEntity {
    private Long id;
    private String objectKey;
    private String originalName;
    private String contentType;
    private String bizType;
    private Long createdBy;
}
