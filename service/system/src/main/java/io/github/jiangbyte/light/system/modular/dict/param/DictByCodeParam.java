package io.github.jiangbyte.light.system.modular.dict.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 按编码查询字典项。
 */
@Data
public class DictByCodeParam {
    private String dict_code;
}
