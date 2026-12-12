package io.github.jiangbyte.light.portal.infrastructure.dao.audit.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 操作审计日志（sys_oper_log，与 system 服务共用，SM3 链式哈希）。
 */
@Data
@TableName("sys_oper_log")
public class SysOperLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 操作人ID
     */
    private Long userId;

    /**
     * 操作人用户名
     */
    private String username;

    /**
     * 模块
     */
    private String module;

    /**
     * 动作
     */
    private String action;

    /**
     * HTTP方法
     */
    private String method;

    /**
     * 请求路径
     */
    private String path;

    /**
     * 请求摘要（已脱敏）
     */
    private String reqBody;

    /**
     * 客户端IP
     */
    private String ip;

    /**
     * 耗时毫秒
     */
    private Integer latencyMs;

    /**
     * 结果：success/fail
     */
    private String result;

    /**
     * 说明（可读摘要）
     */
    private String message;

    /**
     * 上一行 SM3
     */
    private String prevHash;

    /**
     * 本行 SM3
     */
    private String rowHash;

    /**
     * 哈希算法版本：0/1=旧「|」拼接，2=长度前缀（对齐 gozero HashVersionLengthPrefixed）。
     */
    private Integer hashVersion;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
