package io.github.jiangbyte.light.system.modular.org.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 组织树节点。
 */
@Data
@Schema(description = "组织树节点")
public class OrgNodeResult {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "parentId；JSON 为数字字符串")
    private Long parentId;
    @Schema(description = "name")
    private String name;
    @Schema(description = "业务码")
    private String code;
    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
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
    @Schema(description = "children")
    private List<OrgNodeResult> children;
}
