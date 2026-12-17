package io.github.jiangbyte.light.system.modular.dict.param;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 字典详情查询。
 */
@Data
public class DictDetailParam {
    @NotNull(message = "id 不能为空")
    private Long id;
}
