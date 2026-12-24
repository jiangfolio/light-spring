package io.github.jiangbyte.light.system.modular.user.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用户分页查询。
 */
@Data
@Schema(description = "用户分页查询")
public class UserPageParam {
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "组织 ID；JSON 为数字字符串")
    private Long orgId;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
}
