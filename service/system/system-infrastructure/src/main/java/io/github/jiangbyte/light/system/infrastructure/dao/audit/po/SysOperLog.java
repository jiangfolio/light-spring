package io.github.jiangbyte.light.system.infrastructure.dao.audit.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

@Data
@TableName("sys_oper_log")
public class SysOperLog {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String username;
    private String module;
    private String action;
    private String method;
    private String path;
    private String reqBody;
    private String ip;
    private Integer latencyMs;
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
