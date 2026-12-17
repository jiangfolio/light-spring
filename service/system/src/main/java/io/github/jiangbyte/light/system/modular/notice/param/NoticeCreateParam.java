package io.github.jiangbyte.light.system.modular.notice.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 公告创建入参。
 */
@Data
public class NoticeCreateParam {
    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "正文不能为空")
    private String content;

    /**
     * 1通知 2公告
     */
    @NotNull(message = "类型不能为空")
    private Integer type;

    /**
     * admin|portal
     */
    @NotBlank(message = "端侧不能为空")
    private String side;

    private Integer sort;
    private String remark;
}
