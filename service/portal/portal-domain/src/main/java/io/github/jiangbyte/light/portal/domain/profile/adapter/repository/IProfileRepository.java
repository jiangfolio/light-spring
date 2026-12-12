package io.github.jiangbyte.light.portal.domain.profile.adapter.repository;

import io.github.jiangbyte.light.portal.domain.profile.model.entity.ProfileAvatarFileEntity;
import io.github.jiangbyte.light.portal.domain.profile.model.entity.ProfileEntity;

import java.util.Optional;

/**
 * 个人中心仓储端口：用户资料读写与头像文件元数据查询。
 */
public interface IProfileRepository {

    /** 按用户 ID 查询用户资料。 */
    Optional<ProfileEntity> findById(long userId);

    /** 按 object_key 查询头像文件元数据。 */
    Optional<ProfileAvatarFileEntity> findAvatarFileByObjectKey(String objectKey);

    /** 主键条件更新昵称（写 updated_by / updated_at）。 */
    void updateNickname(long userId, String nickname);

    /** 主键条件更新头像 object_key（写 updated_by / updated_at）。 */
    void updateAvatar(long userId, String avatar);

    /** 按主键删除文件元数据（清理旧头像）。 */
    void deleteAvatarFile(long fileId);
}
