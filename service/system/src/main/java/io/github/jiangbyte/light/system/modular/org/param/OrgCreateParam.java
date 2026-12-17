package io.github.jiangbyte.light.system.modular.org.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 组织创建入参。
 */
@Data
public class OrgCreateParam {
    private Long parentId;

    @NotBlank(message = "组织名称不能为空")
    private String name;

    @NotBlank(message = "组织编码不能为空")
    private String code;

    private Integer sort;
    private Integer status;
}
