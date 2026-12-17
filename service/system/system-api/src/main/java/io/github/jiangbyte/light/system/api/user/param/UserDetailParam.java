package io.github.jiangbyte.light.system.api.user.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 用户详情查询。
 */
@Data
public class UserDetailParam {
    private Long id;
}
