package io.github.jiangbyte.light.system.modular.user.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用户资源树查询（user_id 缺省取当前登录人）。
 */
@Data
@Schema(description = "用户资源树查询（user_id 缺省取当前登录人）")
public class UserResourcesParam {
    @Schema(description = "用户 ID；JSON 为数字字符串")
    private Long userId;
}
