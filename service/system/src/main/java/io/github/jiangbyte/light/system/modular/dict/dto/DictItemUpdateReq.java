package io.github.jiangbyte.light.system.modular.dict.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 字典项更新入参。
 */
@Data
public class DictItemUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String label;
    private String value;
    private String sort;
    private String status;
    private String remark;
}
