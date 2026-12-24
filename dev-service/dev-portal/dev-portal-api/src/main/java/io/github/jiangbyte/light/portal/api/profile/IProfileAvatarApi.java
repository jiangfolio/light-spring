package io.github.jiangbyte.light.portal.api.profile;

import io.github.jiangbyte.light.shared.core.response.IdParam;
import io.github.jiangbyte.light.portal.api.profile.param.ProfileAvatarUpdateParam;
import io.github.jiangbyte.light.shared.core.response.Result;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * 门户头像 HTTP 契约：二进制读流与 object_key 更新。
 */
public interface IProfileAvatarApi {

    /**
     * 获取头像二进制流（内联展示，无需登录，不走 JSON 包络）。
     */
    ResponseEntity<Resource> get(IdParam query);

    /**
     * 更新头像 object_key。
     */
    Result<Void> update(ProfileAvatarUpdateParam req);
}
