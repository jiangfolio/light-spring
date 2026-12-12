package io.github.jiangbyte.light.system.cases.biz.user.service;

import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserCreateReq;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserDetailQuery;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserItem;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserPageQuery;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserUnlockReq;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserUpdateReq;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;

/**
 * 门户用户应用服务用例契约。
 */
public interface IBizUserCase {

    /**
     * 创建门户用户：用户名唯一 + 密码策略，置强制改密。
     */
    IdResp create(BizUserCreateReq req);

    /**
     * 删除门户用户：清密码历史后删行。
     */
    void delete(IdsReq req);

    /**
     * 门户用户详情。
     */
    BizUserItem detail(BizUserDetailQuery query);

    /**
     * 门户用户分页列表。
     */
    PageResult<BizUserItem> page(BizUserPageQuery query);

    /**
     * 解锁门户用户：清失败计数与锁定时间。
     */
    void unlock(BizUserUnlockReq req);

    /**
     * 更新门户用户：仅更新传入字段；改密走策略与历史；状态流转带锁定副作用。
     */
    void update(BizUserUpdateReq req);
}
