package io.github.jiangbyte.light.system.domain.notice.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 通知公告领域实体（无持久化注解）。
 */
@Data
public class NoticeEntity {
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
