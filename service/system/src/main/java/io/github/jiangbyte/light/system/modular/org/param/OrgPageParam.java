package io.github.jiangbyte.light.system.modular.org.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 组织分页查询。
 */
@Data
public class OrgPageParam {
    private Long page;
    private Long page_size;
    private String name;
    private String code;
    private Integer status;
}
