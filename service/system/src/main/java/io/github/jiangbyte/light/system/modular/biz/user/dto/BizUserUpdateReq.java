package io.github.jiangbyte.light.system.modular.biz.user.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 门户用户更新入参（仅更新传入字段）。
 */
@Data
public class BizUserUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String nickname;
    private String password;
    private String status;
}
