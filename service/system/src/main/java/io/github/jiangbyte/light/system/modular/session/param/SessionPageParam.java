package io.github.jiangbyte.light.system.modular.session.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 会话分页查询（realm 缺省报业务错误）。
 */
@Data
public class SessionPageParam {
    private Long page;
    private Long page_size;
    private String realm;
    private String username;
}
