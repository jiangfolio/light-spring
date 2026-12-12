package io.github.jiangbyte.light.system.modular.resource.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源更新入参（仅更新传入字段）。
 */
@Data
public class ResourceUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String parentId;
    private String name;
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
