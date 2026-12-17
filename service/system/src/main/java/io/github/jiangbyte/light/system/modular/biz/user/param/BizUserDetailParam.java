package io.github.jiangbyte.light.system.modular.biz.user.param;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 门户用户详情查询。
 */
@Data
public class BizUserDetailParam {
    @NotNull(message = "id 不能为空")
    private Long id;
}
