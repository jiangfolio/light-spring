package io.github.jiangbyte.light.portal.infrastructure.dao.audit.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 登录审计日志（sys_login_log，与 system 服务共用，SM3 链式哈希）。
 */
@Data
@TableName("sys_login_log")
public class SysLoginLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String username;
    private String ip;
    private String userAgent;
    private String result;
    private String message;
    private String prevHash;
    private String rowHash;

    /**
     * 哈希算法版本：0/1=旧「|」拼接，2=长度前缀（对齐 gozero HashVersionLengthPrefixed）。
     */
    private Integer hashVersion;

    private LocalDateTime createdAt;
}
