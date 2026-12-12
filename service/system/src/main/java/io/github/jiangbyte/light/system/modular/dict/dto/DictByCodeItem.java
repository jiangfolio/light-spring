package io.github.jiangbyte.light.system.modular.dict.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 字典项精简行。
 */
@Data
public class DictByCodeItem {
    private String label;
    private String value;
    private String sort;
}
