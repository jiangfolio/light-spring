package io.github.jiangbyte.light.portal.api.profile;

import io.github.jiangbyte.light.portal.api.profile.result.MeResult;
import io.github.jiangbyte.light.portal.api.profile.param.ProfileUpdateParam;
import io.github.jiangbyte.light.shared.core.response.Result;

/**
 * 门户个人中心 HTTP 契约：当前用户信息与昵称更新。
 */
public interface IProfileManageApi {

    /**
     * 当前用户信息。
     */
    Result<MeResult> me();

    /**
     * 更新昵称。
     */
    Result<Void> update(ProfileUpdateParam req);
}
