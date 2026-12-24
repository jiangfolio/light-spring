package io.github.jiangbyte.light.system.api.profile;

import io.github.jiangbyte.light.system.api.profile.result.ProfileMeResult;
import io.github.jiangbyte.light.system.api.profile.param.ProfileUpdateParam;
import io.github.jiangbyte.light.shared.core.response.Result;

/**
 * 个人中心 HTTP 契约。
 */
public interface IProfileApi {

    /**
     * 个人中心-当前用户信息。
     */
    Result<ProfileMeResult> me();

    /**
     * 个人中心-更新（昵称）。
     */
    Result<Void> update(ProfileUpdateParam req);
}
