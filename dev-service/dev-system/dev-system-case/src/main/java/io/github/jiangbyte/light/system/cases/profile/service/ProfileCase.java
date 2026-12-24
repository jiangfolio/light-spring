package io.github.jiangbyte.light.system.cases.profile.service;

import io.github.jiangbyte.light.system.domain.profile.model.entity.ProfileEntity;
import io.github.jiangbyte.light.system.domain.profile.service.IProfileService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 个人中心用例：直接委托领域服务。
 */
@Service
@RequiredArgsConstructor
public class ProfileCase implements IProfileCase {

    private final IProfileService profileService;

    @Override
    public ProfileEntity me() {
        return profileService.me();
    }

    @Override
    public void update(String nickname) {
        profileService.update(nickname);
    }
}
