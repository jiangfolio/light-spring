package io.github.jiangbyte.light.system.api.notice.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 公告更新入参（仅更新传入字段）。
 */
@Data
public class NoticeUpdateParam {
    @NotNull(message = "id 不能为空")
    private Long id;

    private String title;
    private String content;
    private String type;

    /**
     * 0草稿 1已发布；发布时记录发布时间
     */
    private Integer status;

    private String side;
    private Integer sort;
    private String remark;
}
