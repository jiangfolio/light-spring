package io.github.jiangbyte.light.system.infrastructure.dao.shortcut.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 用户工作台快捷入口表 sys_user_shortcut。
 */
@Data
@TableName("sys_user_shortcut")
public class SysShortcut {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long resourceId;
    private Integer sort;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
