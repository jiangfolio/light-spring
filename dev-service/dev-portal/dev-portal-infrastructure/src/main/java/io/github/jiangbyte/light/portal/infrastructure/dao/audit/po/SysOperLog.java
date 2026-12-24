package io.github.jiangbyte.light.portal.infrastructure.dao.audit.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 操作审计日志（sys_oper_log，与 system 服务共用，SM3 链式哈希）。
 */
@Data
@TableName("sys_oper_log")
@Schema(description = "操作审计日志（sys_oper_log，与 system 服务共用，SM3 链式哈希）")
public class SysOperLog {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    /**
     * 操作人ID
     */
    @Schema(description = "操作人ID；JSON 为数字字符串")
    private Long userId;

    /**
     * 操作人用户名
     */
    @Schema(description = "操作人用户名")
    private String username;

    /**
     * 模块
     */
    @Schema(description = "模块")
    private String module;

    /**
     * 动作
     */
    @Schema(description = "动作")
    private String action;

    /**
     * HTTP方法
     */
    @Schema(description = "HTTP方法")
    private String method;

    /**
     * 请求路径
     */
    @Schema(description = "请求路径")
    private String path;

    /**
     * 请求摘要（已脱敏）
     */
    @Schema(description = "请求摘要（已脱敏）")
    private String reqBody;

    /**
     * 客户端IP
     */
    @Schema(description = "客户端IP")
    private String ip;

    /**
     * 耗时毫秒
     */
    @Schema(description = "耗时毫秒；JSON 为数字字符串")
    private Integer latencyMs;

    /**
     * 结果：success/fail
     */
    @Schema(description = "结果：success/fail")
    private String result;

    /**
     * 说明（可读摘要）
     */
    @Schema(description = "说明（可读摘要）")
    private String message;

    /**
     * 上一行 SM3
     */
    @Schema(description = "上一行 SM3")
    private String prevHash;

    /**
     * 本行 SM3
     */
    @Schema(description = "本行 SM3")
    private String rowHash;

    /**
     * 哈希算法版本：0/1=旧「|」拼接，2=长度前缀。
     */
    @Schema(description = "哈希算法版本：0/1=旧「|」拼接，2=长度前缀；JSON 为数字字符串")
    private Integer hashVersion;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    /** 逻辑删除标记：0未删除 1已删除。当前未启用逻辑删除，删除仍为物理删除。 */
    @Schema(description = "逻辑删除标记：0未删除 1已删除；JSON 为数字字符串")
    private Integer deleted;
}
