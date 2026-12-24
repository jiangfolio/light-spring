package io.github.jiangbyte.light.system.modular.biz.user.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 门户用户分页查询。
 */
@Data
@Schema(description = "门户用户分页查询")
public class BizUserPageParam {
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
}
