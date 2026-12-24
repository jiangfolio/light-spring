package io.github.jiangbyte.light.system.api.user;

import io.github.jiangbyte.light.shared.core.response.IdParam;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.user.param.UserAvatarUpdateParam;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * 用户头像 HTTP 契约。
 */
public interface IUserAvatarApi {

    /**
     * 获取用户头像（公开，直接回流式文件；异常时走 JSON 包络）。
     */
    ResponseEntity<Resource> avatar(IdParam query);

    /**
     * 更新用户头像（当前登录人）。
     */
    Result<Void> update(UserAvatarUpdateParam req);
}
