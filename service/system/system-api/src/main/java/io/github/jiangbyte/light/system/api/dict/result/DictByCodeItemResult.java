package io.github.jiangbyte.light.system.api.dict.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 字典项精简行。
 */
@Data
public class DictByCodeItemResult {
    private String label;
    private String value;
    private Integer sort;
}
