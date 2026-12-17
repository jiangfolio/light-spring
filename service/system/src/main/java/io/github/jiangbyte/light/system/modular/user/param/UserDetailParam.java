package io.github.jiangbyte.light.system.modular.user.param;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 用户详情查询。
 */
@Data
public class UserDetailParam {
    @NotNull(message = "id 不能为空")
    private Long id;
}
