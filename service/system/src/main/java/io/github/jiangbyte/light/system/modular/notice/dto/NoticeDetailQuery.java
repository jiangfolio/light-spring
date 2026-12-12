package io.github.jiangbyte.light.system.modular.notice.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 公告详情查询。
 */
@Data
public class NoticeDetailQuery {
    private String id;
}
