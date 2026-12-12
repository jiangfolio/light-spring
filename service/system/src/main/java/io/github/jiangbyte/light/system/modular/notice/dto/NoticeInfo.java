package io.github.jiangbyte.light.system.modular.notice.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 公告行。
 */
@Data
public class NoticeInfo {
    private String id;
    private String title;
    private String content;
    private String type;
    private String status;
    private String side;
    private String sort;
    private LocalDateTime publishAt;
    private String remark;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
