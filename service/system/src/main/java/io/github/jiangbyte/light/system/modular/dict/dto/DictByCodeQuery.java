package io.github.jiangbyte.light.system.modular.dict.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 按编码查询字典项。
 */
@Data
public class DictByCodeQuery {
    private String dict_code;
}
