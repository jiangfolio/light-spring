package io.github.jiangbyte.light.system.modular.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 用户资源树查询（user_id 缺省取当前登录人）。
 */
@Data
public class UserResourcesQuery {
    private String user_id;
}
