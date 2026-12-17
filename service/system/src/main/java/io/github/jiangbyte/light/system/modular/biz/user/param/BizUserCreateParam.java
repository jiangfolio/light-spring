package io.github.jiangbyte.light.system.modular.biz.user.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 门户用户创建入参。
 */
@Data
public class BizUserCreateParam {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    private String nickname;
    private Integer status;
}
