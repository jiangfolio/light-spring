package io.github.jiangbyte.light.portal.domain.profile.service;

import io.github.jiangbyte.light.portal.domain.profile.model.entity.ProfileAvatarFileEntity;
import io.github.jiangbyte.light.portal.domain.profile.model.entity.ProfileEntity;

/**
 * 个人中心领域服务：昵称规则、当前用户资料用例与头像规则校验。
 */
public interface IProfileService {

    /** 当前登录用户资料（缺失 404）。 */
    ProfileEntity me();

    /** 更新当前用户昵称（归一化、未变化短路、写审计摘要）。 */
    void update(String nickname);

    /** 昵称去空白、非空、上限 64 码点。 */
    String requireNickname(String nickname);

    /** 头像 object_key 规范化后必须为 biz/ 前缀，否则 400。 */
    String requireAvatarObjectKey(String normalizedKey);

    /** 是否为合法的 biz/ 前缀头像 object_key。 */
    boolean isAvatarObjectKey(String avatarKey);

    /** 文件元数据是否可用作头像（存在且 biz_type=avatar）。 */
    boolean isAvatarFile(ProfileAvatarFileEntity file);

    /** 更新头像时的归属与类型校验：本人上传、biz_type=avatar。 */
    void checkAvatarOwnership(ProfileAvatarFileEntity file, long userId);
}
