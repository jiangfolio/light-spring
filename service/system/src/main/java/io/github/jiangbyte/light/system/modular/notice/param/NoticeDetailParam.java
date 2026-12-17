package io.github.jiangbyte.light.system.modular.notice.param;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 公告详情查询。
 */
@Data
public class NoticeDetailParam {
    @NotNull(message = "id 不能为空")
    private Long id;
}
