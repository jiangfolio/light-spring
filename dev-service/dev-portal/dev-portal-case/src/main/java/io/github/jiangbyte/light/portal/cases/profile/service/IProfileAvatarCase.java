package io.github.jiangbyte.light.portal.cases.profile.service;

import io.github.jiangbyte.light.portal.api.profile.param.ProfileAvatarUpdateParam;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * 门户头像用例契约：公开读图与 object_key 更新。
 */
public interface IProfileAvatarCase {

    /**
     * 读取用户头像二进制流（内联展示，无需登录）。
     */
    ResponseEntity<Resource> get(String id);

    /**
     * 更新当前用户头像 object_key。
     */
    void update(ProfileAvatarUpdateParam req);
}
