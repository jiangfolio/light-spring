package io.github.jiangbyte.light.system.modular.biz.user.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 门户用户详情查询。
 */
@Data
public class BizUserDetailQuery {
    private String id;
}
