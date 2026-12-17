package io.github.jiangbyte.light.portal.modular.profile.result;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 当前用户信息响应。
 */
@Data
public class MeResult {

    /**
     * 用户 ID（数字字符串）
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像 object_key
     */
    private String avatar;

    /**
     * 绑定邮箱（未绑定为空串）
     */
    private String email;

    /**
     * 状态："1" 启用 "0" 停用
     */
    private Integer status;

    /**
     * 注册时间（yyyy-MM-dd HH:mm:ss）
     */
    private LocalDateTime createdAt;

    /**
     * 最近更新时间（yyyy-MM-dd HH:mm:ss）
     */
    private LocalDateTime updatedAt;
}
