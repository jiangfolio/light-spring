package io.github.jiangbyte.light.system.cases.profile.service;

import io.github.jiangbyte.light.system.domain.profile.model.entity.ProfileEntity;

/**
 * 个人中心用例（薄用例：直接委托领域服务）。
 */
public interface IProfileCase {

    /** 当前登录用户资料。 */
    ProfileEntity me();

    /** 更新当前用户昵称。 */
    void update(String nickname);
}
