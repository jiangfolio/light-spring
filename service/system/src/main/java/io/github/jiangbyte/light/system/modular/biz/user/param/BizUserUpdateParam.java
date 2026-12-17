package io.github.jiangbyte.light.system.modular.biz.user.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 门户用户更新入参（仅更新传入字段）。
 */
@Data
public class BizUserUpdateParam {
    @NotNull(message = "id 不能为空")
    private Long id;

    private String nickname;
    private String password;
    private Integer status;
}
