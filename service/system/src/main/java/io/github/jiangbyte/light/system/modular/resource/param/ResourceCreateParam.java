package io.github.jiangbyte.light.system.modular.resource.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源创建入参。
 */
@Data
public class ResourceCreateParam {
    private Long parentId;

    @NotBlank(message = "资源名称不能为空")
    private String name;

    /**
     * directory/menu/button
     */
    @NotBlank(message = "资源类型不能为空")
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
