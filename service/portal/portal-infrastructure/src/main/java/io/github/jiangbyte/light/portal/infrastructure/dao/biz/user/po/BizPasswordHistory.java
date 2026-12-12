package io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 表 biz_password_history：门户用户密码历史（用于禁止复用近期密码）。
 */
@Data
@TableName("biz_password_history")
public class BizPasswordHistory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String passwordHash;
    private LocalDateTime createdAt;
}
