package io.github.jiangbyte.light.system.domain.audit.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.domain.audit.adapter.port.IAuditHashPort;
import io.github.jiangbyte.light.system.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.system.domain.audit.model.entity.OperLogEntity;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.util.IdUtil;
import io.github.jiangbyte.light.types.util.TimeUtil;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 审计领域服务实现：查询过滤器校验、SM3 哈希链完整性规则。
 *
 * <p>哈希算法不在此重复实现：通过 {@link IAuditHashPort} 委托 shared 安全工具 {@code AuditHash}， 兼容历史 V1「|」拼接与 V2
 * 长度前缀两种行版本。
 */
@Service
@RequiredArgsConstructor
public class AuditService implements IAuditService {

    /**
     * 长度前缀哈希版本（对齐 gozero audit.HashVersionLengthPrefixed）。
     */
    private static final int HASH_VERSION_V2 = 2;

    private static final int DEFAULT_LIMIT = 200;
    private static final int MAX_LIMIT = 2000;
    private static final int MAX_EXPORT_DAYS = 31;

    private final IAuditHashPort hashPort;

    @Override
    public int resolveIntegrityLimit(String raw) {
        // 默认 200，非法/小于 1 回落默认，上限 2000
        int limit = IdUtil.toInt(raw, "limit", DEFAULT_LIMIT);
        if (limit < 1) {
            limit = DEFAULT_LIMIT;
        }
        if (limit > MAX_LIMIT) {
            limit = MAX_LIMIT;
        }
        return limit;
    }

    @Override
    public ExportWindow resolveExportWindow(String createdFrom, String createdTo) {
        // 1. 导出必须带时间窗，避免全表扫
        if (StrUtil.isBlank(createdFrom) || StrUtil.isBlank(createdTo)) {
            throw BizException.badRequest("created_from 与 created_to 不能为空");
        }
        LocalDateTime begin = TimeUtil.parse(createdFrom);
        LocalDateTime end = TimeUtil.parse(createdTo);
        if (begin == null || end == null) {
            throw BizException.badRequest("时间格式无效");
        }
        // 2. 时间窗校验：to > from 且跨度不超过 31 天（对齐 gozero）
        if (!end.isAfter(begin)) {
            throw BizException.badRequest("created_to 须晚于 created_from");
        }
        if (Duration.between(begin, end).toDays() > MAX_EXPORT_DAYS) {
            throw BizException.badRequest("导出时间跨度不能超过 31 天");
        }
        return new ExportWindow(begin, end);
    }

    @Override
    public IntegrityResult checkLoginIntegrity(List<LoginLogEntity> source) {
        int checked = 0;
        try {
            // 1. 恢复时间正序，便于链式衔接校验
            List<LoginLogEntity> rows = new ArrayList<>(source);
            Collections.reverse(rows);
            checked = rows.size();
            // 2. 校验窗口内相邻行衔接与本行哈希重算
            for (int i = 0; i < rows.size(); i++) {
                LoginLogEntity row = rows.get(i);
                if (i > 0
                        && !blank(row.getPrevHash()).equals(blank(rows.get(i - 1).getRowHash()))) {
                    return new IntegrityResult(
                            false, checked, "登录日志第 " + row.getId() + " 行链断裂，疑似被篡改");
                }
                if (!expectedLoginHash(row).equalsIgnoreCase(blank(row.getRowHash()))) {
                    return new IntegrityResult(
                            false, checked, "登录日志第 " + row.getId() + " 行哈希不匹配，疑似被篡改");
                }
            }
            return new IntegrityResult(true, checked, "登录日志链校验通过 " + checked + " 条");
        } catch (Exception ex) {
            // 3. 查询失败不得误报「完整」
            return new IntegrityResult(false, checked, "审计日志查询失败：" + ex.getMessage());
        }
    }

    @Override
    public IntegrityResult checkOperIntegrity(List<OperLogEntity> source) {
        int checked = 0;
        try {
            // 1. 恢复时间正序，便于链式衔接校验
            List<OperLogEntity> rows = new ArrayList<>(source);
            Collections.reverse(rows);
            checked = rows.size();
            // 2. 校验窗口内相邻行衔接与本行哈希重算
            for (int i = 0; i < rows.size(); i++) {
                OperLogEntity row = rows.get(i);
                if (i > 0
                        && !blank(row.getPrevHash()).equals(blank(rows.get(i - 1).getRowHash()))) {
                    return new IntegrityResult(
                            false, checked, "操作日志第 " + row.getId() + " 行链断裂，疑似被篡改");
                }
                if (!expectedOperHash(row).equalsIgnoreCase(blank(row.getRowHash()))) {
                    return new IntegrityResult(
                            false, checked, "操作日志第 " + row.getId() + " 行哈希不匹配，疑似被篡改");
                }
            }
            return new IntegrityResult(true, checked, "操作日志链校验通过 " + checked + " 条");
        } catch (Exception ex) {
            // 3. 查询失败不得误报「完整」
            return new IntegrityResult(false, checked, "审计日志查询失败：" + ex.getMessage());
        }
    }

    /**
     * 版本门控：v>=2 用长度前缀，否则用旧「|」拼接（兼容历史行）。
     */
    private String expectedLoginHash(LoginLogEntity row) {
        int version = row.getHashVersion() == null ? 0 : row.getHashVersion();
        if (version >= HASH_VERSION_V2) {
            return hashPort.loginV2(
                    String.valueOf(row.getUserId()),
                    row.getUsername(),
                    row.getIp(),
                    row.getUserAgent(),
                    row.getResult(),
                    row.getMessage(),
                    row.getPrevHash());
        }
        return hashPort.sm3Hex(blank(row.getPrevHash()) + "\n" + loginPayload(row));
    }

    /**
     * 版本门控：v>=2 用长度前缀，否则用旧「|」拼接（兼容历史行）。
     */
    private String expectedOperHash(OperLogEntity row) {
        int version = row.getHashVersion() == null ? 0 : row.getHashVersion();
        if (version >= HASH_VERSION_V2) {
            return hashPort.operV2(
                    String.valueOf(row.getUserId()),
                    row.getUsername(),
                    row.getModule(),
                    row.getAction(),
                    row.getMethod(),
                    row.getPath(),
                    row.getReqBody(),
                    row.getIp(),
                    String.valueOf(row.getLatencyMs()),
                    row.getResult(),
                    row.getMessage(),
                    row.getPrevHash());
        }
        return hashPort.sm3Hex(blank(row.getPrevHash()) + "\n" + operPayload(row));
    }

    /**
     * 登录日志旧链载荷。
     */
    private String loginPayload(LoginLogEntity row) {
        return row.getUserId()
                + "|"
                + row.getUsername()
                + "|"
                + row.getIp()
                + "|"
                + row.getUserAgent()
                + "|"
                + row.getResult()
                + "|"
                + row.getMessage()
                + "|"
                + TimeUtil.format(row.getCreatedAt());
    }

    /**
     * 操作日志旧链载荷。
     */
    private String operPayload(OperLogEntity row) {
        return row.getUserId()
                + "|"
                + row.getUsername()
                + "|"
                + row.getModule()
                + "|"
                + row.getAction()
                + "|"
                + row.getMethod()
                + "|"
                + row.getPath()
                + "|"
                + row.getReqBody()
                + "|"
                + row.getIp()
                + "|"
                + row.getLatencyMs()
                + "|"
                + row.getResult()
                + "|"
                + row.getMessage()
                + "|"
                + TimeUtil.format(row.getCreatedAt());
    }

    private static String blank(String value) {
        return StrUtil.blankToDefault(value, "");
    }
}
