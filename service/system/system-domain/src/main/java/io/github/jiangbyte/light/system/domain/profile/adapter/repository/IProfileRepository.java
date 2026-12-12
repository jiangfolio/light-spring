package io.github.jiangbyte.light.system.domain.profile.adapter.repository;

import io.github.jiangbyte.light.system.domain.profile.model.entity.ProfileEntity;

/**
 * 个人中心仓储端口：领域只声明「要取什么/存什么」，实现落在 infrastructure。
 */
public interface IProfileRepository {

    /** 按用户 ID 读取个人中心读模型（含组织名）。 */
    ProfileEntity findById(long id);

    /** 更新昵称（列级更新，写操作人）。 */
    void updateNickname(long id, String nickname, long operator);
}
