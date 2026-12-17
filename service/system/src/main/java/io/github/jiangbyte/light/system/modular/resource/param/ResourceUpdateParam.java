package io.github.jiangbyte.light.system.modular.resource.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源更新入参（仅更新传入字段）。
 */
@Data
public class ResourceUpdateParam {
    @NotNull(message = "id 不能为空")
    private Long id;

    private Long parentId;
    private String name;
    private String type;
    private String permCode;
    private String path;
    private String componentPath;
    private String redirect;
    private String routeName;
    private String icon;
    private Integer hidden;
    private Integer keepAlive;
    private Integer affix;
    private Integer sort;
    private Integer status;
}
