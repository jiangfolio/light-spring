package io.github.jiangbyte.light.system.api.dict.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 按编码查询响应。
 */
@Data
public class DictByCodeResult {
    private List<DictByCodeItemResult> items;
}
