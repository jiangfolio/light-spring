package io.github.jiangbyte.light.portal.modular.profile.result;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 当前用户信息响应。
 */
@Data
@Schema(description = "当前用户信息响应")
public class MeResult {

    /**
     * 用户 ID（数字字符串）
     */
    @Schema(description = "用户 ID（数字字符串）")
    private Long id;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String username;

    /**
     * 昵称
     */
    @Schema(description = "昵称")
    private String nickname;

    /**
     * 头像 object_key
     */
    @Schema(description = "头像 object_key")
    private String avatar;

    /**
     * 绑定邮箱（未绑定为空串）
     */
    @Schema(description = "绑定邮箱（未绑定为空串）")
    private String email;

    /**
     * 状态："1" 启用 "0" 停用
     */
    @Schema(description = "状态：'1' 启用 '0' 停用；JSON 为数字字符串")
    private Integer status;

    /**
     * 注册时间（yyyy-MM-dd HH:mm:ss）
     */
    @Schema(description = "注册时间（yyyy-MM-dd HH:mm:ss）")
    private LocalDateTime createdAt;

    /**
     * 最近更新时间（yyyy-MM-dd HH:mm:ss）
     */
    @Schema(description = "最近更新时间（yyyy-MM-dd HH:mm:ss）")
    private LocalDateTime updatedAt;
}
