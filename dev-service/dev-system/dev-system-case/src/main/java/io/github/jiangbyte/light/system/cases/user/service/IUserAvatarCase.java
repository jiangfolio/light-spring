package io.github.jiangbyte.light.system.cases.user.service;

import io.github.jiangbyte.light.system.api.user.param.UserAvatarUpdateParam;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * 用户头像用例接口。
 */
public interface IUserAvatarCase {

    /**
     * 读取用户头像二进制流（公开端点；非法 key / 缺失一律 404「头像不存在」）。
     */
    ResponseEntity<Resource> avatar(String idRaw);

    /**
     * 更新当前登录用户头像 object_key（本人上传且 biz_type=avatar）。
     */
    void update(UserAvatarUpdateParam req);
}
