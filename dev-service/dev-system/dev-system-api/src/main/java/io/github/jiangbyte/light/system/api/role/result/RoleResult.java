package io.github.jiangbyte.light.system.api.role.result;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 角色行。
 */
@Data
@Schema(description = "角色行")
public class RoleResult {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "name")
    private String name;
    @Schema(description = "业务码")
    private String code;
    @Schema(description = "dataScope；JSON 为数字字符串")
    private Integer dataScope;
    @Schema(description = "orgIds；JSON 为数字字符串")
    private List<Long> orgIds;
    @Schema(description = "resourceIds；JSON 为数字字符串")
    private List<Long> resourceIds;
    @Schema(description = "remark")
    private String remark;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
    @Schema(description = "创建人；JSON 为数字字符串")
    private Long createdBy;
    @Schema(description = "更新人；JSON 为数字字符串")
    private Long updatedBy;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
