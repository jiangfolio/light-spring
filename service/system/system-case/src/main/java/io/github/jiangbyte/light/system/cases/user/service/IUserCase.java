package io.github.jiangbyte.light.system.cases.user.service;

import io.github.jiangbyte.light.system.api.user.param.UserCreateParam;
import io.github.jiangbyte.light.system.api.user.param.UserDetailParam;
import io.github.jiangbyte.light.system.api.user.result.UserResult;
import io.github.jiangbyte.light.system.api.user.param.UserPageParam;
import io.github.jiangbyte.light.system.api.user.param.UserUnlockParam;
import io.github.jiangbyte.light.system.api.user.param.UserUpdateParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.IdsParam;

/**
 * 系统用户管理用例接口。
 */
public interface IUserCase {

    /**
     * 创建用户：组织 / 用户名 / 密码三重校验，置强制改密。
     */
    void create(UserCreateParam req);

    /**
     * 删除用户：需二次确认；保护账号（持 super_admin）与本人不可删。
     */
    void delete(IdsParam req);

    /**
     * 用户详情（含角色 ID 列表）。
     */
    UserResult detail(UserDetailParam query);

    /**
     * 用户分页列表（角色批量补齐，避免 N+1）。
     */
    Page<UserResult> page(Page<?> page, UserPageParam query);

    /**
     * 解锁用户：清失败计数与锁定时间（显式置 NULL）。
     */
    void unlock(UserUnlockParam req);

    /**
     * 更新用户：仅更新传入字段；改密走二次确认 + 策略 + 历史并踢会话；状态流转带锁定副作用。
     */
    void update(UserUpdateParam req);
}
