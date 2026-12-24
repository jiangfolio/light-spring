package io.github.jiangbyte.light.system.modular.org.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 组织分页查询。
 */
@Data
@Schema(description = "组织分页查询")
public class OrgPageParam {
    @Schema(description = "name")
    private String name;
    @Schema(description = "业务码")
    private String code;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
}
