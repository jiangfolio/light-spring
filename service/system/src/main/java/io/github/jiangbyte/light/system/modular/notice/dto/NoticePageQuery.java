package io.github.jiangbyte.light.system.modular.notice.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 公告分页查询。
 */
@Data
public class NoticePageQuery {
    private String page;
    private String page_size;
    private String side;
    private String title;
    private String type;
    private String status;
}
