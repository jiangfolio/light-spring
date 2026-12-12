package io.github.jiangbyte.light.system.modular.org.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 组织创建入参。
 */
@Data
public class OrgCreateReq {
    private String parentId;

    @NotBlank(message = "组织名称不能为空")
    private String name;

    @NotBlank(message = "组织编码不能为空")
    private String code;

    private String sort;
    private String status;
}
