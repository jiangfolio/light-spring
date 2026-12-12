package io.github.jiangbyte.light.system.infrastructure.dao.user.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

@Data
@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orgId;
    private String username;
    private String passwordHash;
    private String nickname;
    private String avatar;
    private String email;
    private Integer status;
    private Integer failCount;
    private LocalDateTime lockedUntil;
    private LocalDateTime passwordChangedAt;
    private Integer mustChangePassword;

    /**
     * 认证代际：改密/停用递增，中间件比对会话快照吊销旧 token。
     */
    private Long authVersion;

    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
