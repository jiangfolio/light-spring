package io.github.jiangbyte.light.system.modular.org.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 组织更新入参（仅更新传入字段）。
 */
@Data
public class OrgUpdateParam {
    @NotNull(message = "id 不能为空")
    private Long id;

    private Long parentId;
    private String name;
    private String code;
    private Integer sort;
    private Integer status;
}
