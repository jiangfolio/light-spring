package io.github.jiangbyte.light.system.cases.user.service;

import io.github.jiangbyte.light.system.api.user.dto.UserCreateReq;
import io.github.jiangbyte.light.system.api.user.dto.UserDetailQuery;
import io.github.jiangbyte.light.system.api.user.dto.UserItem;
import io.github.jiangbyte.light.system.api.user.dto.UserPageQuery;
import io.github.jiangbyte.light.system.api.user.dto.UserUnlockReq;
import io.github.jiangbyte.light.system.api.user.dto.UserUpdateReq;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;

/**
 * 系统用户管理用例接口。
 */
public interface IUserCase {

    /**
     * 创建用户：组织 / 用户名 / 密码三重校验，置强制改密。
     */
    IdResp create(UserCreateReq req);

    /**
     * 删除用户：需二次确认；保护账号（持 super_admin）与本人不可删。
     */
    void delete(IdsReq req);

    /**
     * 用户详情（含角色 ID 列表）。
     */
    UserItem detail(UserDetailQuery query);

    /**
     * 用户分页列表（角色批量补齐，避免 N+1）。
     */
    PageResult<UserItem> page(UserPageQuery query);

    /**
     * 解锁用户：清失败计数与锁定时间（显式置 NULL）。
     */
    void unlock(UserUnlockReq req);

    /**
     * 更新用户：仅更新传入字段；改密走二次确认 + 策略 + 历史并踢会话；状态流转带锁定副作用。
     */
    void update(UserUpdateReq req);
}
