package io.github.jiangbyte.light.system.modular.resource.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 资源更新入参（仅更新传入字段）。
 */
@Data
@Schema(description = "资源更新入参（仅更新传入字段）")
public class ResourceUpdateParam {
    @NotNull(message = "id 不能为空")
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "parentId；JSON 为数字字符串")
    private Long parentId;
    @Schema(description = "name")
    private String name;
    @Schema(description = "type")
    private String type;
    @Schema(description = "permCode")
    private String permCode;
    @Schema(description = "path")
    private String path;
    @Schema(description = "componentPath")
    private String componentPath;
    @Schema(description = "redirect")
    private String redirect;
    @Schema(description = "routeName")
    private String routeName;
    @Schema(description = "icon")
    private String icon;
    @Schema(description = "hidden；JSON 为数字字符串")
    private Integer hidden;
    @Schema(description = "keepAlive；JSON 为数字字符串")
    private Integer keepAlive;
    @Schema(description = "affix；JSON 为数字字符串")
    private Integer affix;
    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
}
