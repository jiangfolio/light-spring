package io.github.jiangbyte.light.system.infrastructure.dao.notice.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 通知公告表 sys_notice。
 */
@Data
@TableName("sys_notice")
public class SysNotice {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;
    private String content;

    /**
     * 类型：1通知 2公告
     */
    private Integer type;

    /**
     * 状态：0草稿 1已发布
     */
    private Integer status;

    /**
     * 端侧：admin|portal
     */
    private String side;

    private Integer sort;
    private LocalDateTime publishAt;
    private String remark;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
