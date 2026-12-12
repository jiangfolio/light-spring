package io.github.jiangbyte.light.system.modular.notice.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 公告更新入参（仅更新传入字段）。
 */
@Data
public class NoticeUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String title;
    private String content;
    private String type;

    /**
     * 0草稿 1已发布；发布时记录发布时间
     */
    private String status;

    private String side;
    private String sort;
    private String remark;
}
