package io.github.jiangbyte.light.system.modular.resource.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源创建入参。
 */
@Data
public class ResourceCreateReq {
    private String parentId;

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
    private String hidden;
    private String keepAlive;
    private String affix;
    private String sort;
    private String status;
}
