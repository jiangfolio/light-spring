package io.github.jiangbyte.light.system.api.biz.user;

import io.github.jiangbyte.light.system.api.biz.user.param.BizUserCreateParam;
import io.github.jiangbyte.light.shared.core.response.IdParam;
import io.github.jiangbyte.light.system.api.biz.user.result.BizUserResult;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserPageParam;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserUnlockParam;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserUpdateParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.shared.core.response.IdsParam;

/**
 * 门户用户管理 HTTP 契约。
 */
public interface IBizUserApi {

    /**
     * 门户用户-创建。
     */
    Result<Void> create(BizUserCreateParam req);

    /**
     * 门户用户-删除。
     */
    Result<Void> delete(IdsParam req);

    /**
     * 门户用户-详情。
     */
    Result<BizUserResult> detail(IdParam query);

    /**
     * 门户用户-分页列表。
     */
    Result<Page<BizUserResult>> page(BizUserPageParam query, Page<BizUserResult> page);

    /**
     * 门户用户-解锁。
     */
    Result<Void> unlock(BizUserUnlockParam req);

    /**
     * 门户用户-更新。
     */
    Result<Void> update(BizUserUpdateParam req);
}
