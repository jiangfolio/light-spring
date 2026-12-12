package io.github.jiangbyte.light.system.modular.org.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 组织树查询。
 */
@Data
public class OrgTreeQuery {
    private String name;
    private String code;
    private String status;
}
