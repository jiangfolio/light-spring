package io.github.jiangbyte.light.system.modular.notice.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 公告行。
 */
@Data
public class NoticeResult {
    private Long id;
    private String title;
    private String content;
    private Integer type;
    private Integer status;
    private String side;
    private Integer sort;
    private LocalDateTime publishAt;
    private String remark;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
