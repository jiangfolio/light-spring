package io.github.jiangbyte.light.system.infrastructure.dao.biz.user.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

@Data
@TableName("biz_password_history")
public class BizPasswordHistory {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String passwordHash;
    private LocalDateTime createdAt;
}
