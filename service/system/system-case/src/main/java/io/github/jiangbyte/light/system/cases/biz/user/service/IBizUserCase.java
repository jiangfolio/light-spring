package io.github.jiangbyte.light.system.cases.biz.user.service;

import io.github.jiangbyte.light.system.api.biz.user.param.BizUserCreateParam;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserDetailParam;
import io.github.jiangbyte.light.system.api.biz.user.result.BizUserResult;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserPageParam;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserUnlockParam;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserUpdateParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.IdsParam;

/**
 * 门户用户应用服务用例契约。
 */
public interface IBizUserCase {

    /**
     * 创建门户用户：用户名唯一 + 密码策略，置强制改密。
     */
    void create(BizUserCreateParam req);

    /**
     * 删除门户用户：清密码历史后删行。
     */
    void delete(IdsParam req);

    /**
     * 门户用户详情。
     */
    BizUserResult detail(BizUserDetailParam query);

    /**
     * 门户用户分页列表。
     */
    Page<BizUserResult> page(Page<?> page, BizUserPageParam query);

    /**
     * 解锁门户用户：清失败计数与锁定时间。
     */
    void unlock(BizUserUnlockParam req);

    /**
     * 更新门户用户：仅更新传入字段；改密走策略与历史；状态流转带锁定副作用。
     */
    void update(BizUserUpdateParam req);
}
