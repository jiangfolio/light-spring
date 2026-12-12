package io.github.jiangbyte.light.system.modular.org.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 组织分页查询。
 */
@Data
public class OrgPageQuery {
    private String page;
    private String page_size;
    private String name;
    private String code;
    private String status;
}
