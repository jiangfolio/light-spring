package io.github.jiangbyte.light.system.modular.org.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 组织更新入参（仅更新传入字段）。
 */
@Data
public class OrgUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String parentId;
    private String name;
    private String code;
    private String sort;
    private String status;
}
