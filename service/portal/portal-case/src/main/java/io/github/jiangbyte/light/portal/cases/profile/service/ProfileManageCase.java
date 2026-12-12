package io.github.jiangbyte.light.portal.cases.profile.service;

import io.github.jiangbyte.light.portal.domain.profile.model.entity.ProfileEntity;
import io.github.jiangbyte.light.portal.domain.profile.service.IProfileService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 门户个人中心用例：委托领域服务读取 / 更新当前用户资料。
 */
@Service
@RequiredArgsConstructor
public class ProfileManageCase implements IProfileManageCase {

    private final IProfileService domainService;

    /**
     * 当前登录用户资料（缺失 404）。
     */
    @Override
    public ProfileEntity me() {
        return domainService.me();
    }

    /**
     * 更新当前用户昵称（归一化、未变化短路、写审计摘要）。
     */
    @Override
    public void update(String nickname) {
        domainService.update(nickname);
    }
}
