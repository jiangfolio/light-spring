package io.github.jiangbyte.light.system.domain.profile.service;

import io.github.jiangbyte.light.system.domain.profile.model.entity.ProfileEntity;

/**
 * 个人中心领域服务：昵称规则与当前用户资料用例。
 */
public interface IProfileService {

    String normalizeNickname(String raw);

    /** 当前登录用户资料（含组织名，缺失 404）。 */
    ProfileEntity me();

    /** 更新当前用户昵称（归一化、未变化短路、写审计摘要）。 */
    void update(String nickname);
}
