package io.github.jiangbyte.light.portal.cases.profile.service;

import io.github.jiangbyte.light.portal.domain.profile.model.entity.ProfileEntity;

/**
 * 门户个人中心用例契约：当前用户资料与昵称更新。
 */
public interface IProfileManageCase {

    /**
     * 当前登录用户资料（缺失 404）。
     */
    ProfileEntity me();

    /**
     * 更新当前用户昵称（归一化、未变化短路、写审计摘要）。
     */
    void update(String nickname);
}
