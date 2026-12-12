package io.github.jiangbyte.light.system.cases.user.service;

import io.github.jiangbyte.light.system.api.user.dto.UserBindRolesReq;

/**
 * 用户角色绑定用例接口。
 */
public interface IUserRoleCase {

    /**
     * 绑定角色：已存在的对跳过，缺失的插入（uk 约束兜底）。
     */
    void bind(UserBindRolesReq req);

    /**
     * 解绑角色：按用户与角色集合删除（500 一批）。
     */
    void unbind(UserBindRolesReq req);
}
