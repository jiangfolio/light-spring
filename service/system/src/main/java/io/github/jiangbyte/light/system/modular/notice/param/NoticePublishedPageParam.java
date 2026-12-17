package io.github.jiangbyte.light.system.modular.notice.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 已发布公告分页查询（固定 status=1）。
 */
@Data
public class NoticePublishedPageParam {
    private Long page;
    private Long page_size;
    private String side;
    private String title;
    private Integer type;
}
