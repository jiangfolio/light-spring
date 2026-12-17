package io.github.jiangbyte.light.system.modular.notice.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 公告分页查询。
 */
@Data
public class NoticePageParam {
    private Long page;
    private Long page_size;
    private String side;
    private String title;
    private Integer type;
    private Integer status;
}
