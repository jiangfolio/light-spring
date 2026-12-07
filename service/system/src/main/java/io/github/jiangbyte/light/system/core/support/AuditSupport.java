package io.github.jiangbyte.light.system.core.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SmUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.util.TimeUtil;
import io.github.jiangbyte.light.system.modular.audit.entity.SysLoginLog;
import io.github.jiangbyte.light.system.modular.audit.entity.SysOperLog;
import io.github.jiangbyte.light.system.modular.audit.mapper.SysLoginLogMapper;
import io.github.jiangbyte.light.system.modular.audit.mapper.SysOperLogMapper;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** 审计日志：登录/操作日志按 SM3 哈希链追加写入，并支持链完整性抽检。 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuditSupport {

  private final SysLoginLogMapper loginLogMapper;
  private final SysOperLogMapper operLogMapper;

  /** 追加一条登录审计（带哈希链）；失败仅记日志不阻断主流程。 */
  public void writeLoginLog(long userId, String username, String result, String message) {
    try {
      // 1. 取链上一行哈希
      String prevHash = lastRowHash(true);
      // 2. 组装行并计算本行 SM3（时间统一截断到毫秒，保证写入与回验一致）
      LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
      SysLoginLog row = new SysLoginLog();
      row.setUserId(userId);
      row.setUsername(StrUtil.blankToDefault(username, ""));
      row.setIp(CurrentUser.clientIp());
      row.setUserAgent(StrUtil.maxLength(CurrentUser.userAgent(), 255));
      row.setResult(result);
      row.setMessage(StrUtil.maxLength(StrUtil.blankToDefault(message, ""), 250));
      row.setPrevHash(prevHash);
      row.setCreatedAt(now);
      row.setRowHash(sm3(prevHash, loginPayload(row)));
      // 3. 落库
      loginLogMapper.insert(row);
    } catch (Exception ex) {
      log.error("写入登录审计失败 user={} result={}", username, result, ex);
    }
  }

  /** 追加一条操作审计（带哈希链）；失败仅记日志不阻断主流程。 */
  public void writeOperLog(
      long userId,
      String username,
      String module,
      String action,
      String method,
      String path,
      String reqBody,
      long latencyMs,
      String result,
      String message) {
    try {
      // 1. 取链上一行哈希
      String prevHash = lastRowHash(false);
      // 2. 组装行并计算本行 SM3
      LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
      SysOperLog row = new SysOperLog();
      row.setUserId(userId);
      row.setUsername(StrUtil.blankToDefault(username, ""));
      row.setModule(StrUtil.blankToDefault(module, ""));
      row.setAction(StrUtil.blankToDefault(action, ""));
      row.setMethod(StrUtil.blankToDefault(method, ""));
      row.setPath(StrUtil.blankToDefault(path, ""));
      row.setReqBody(StrUtil.maxLength(StrUtil.blankToDefault(reqBody, ""), 2000));
      row.setIp(CurrentUser.clientIp());
      row.setLatencyMs((int) Math.min(latencyMs, Integer.MAX_VALUE));
      row.setResult(result);
      row.setMessage(StrUtil.maxLength(StrUtil.blankToDefault(message, ""), 500));
      row.setPrevHash(prevHash);
      row.setCreatedAt(now);
      row.setRowHash(sm3(prevHash, operPayload(row)));
      // 3. 落库
      operLogMapper.insert(row);
    } catch (Exception ex) {
      log.error("写入操作审计失败 user={} {}.{}", username, module, action, ex);
    }
  }

  /** 审计完整性抽检结果：窗口内哈希链衔接与本行哈希双校验。 */
  public record IntegrityResult(boolean ok, int checked, String message) {}

  /** 抽检近期 N 条审计记录的哈希链完整性。 */
  public IntegrityResult checkIntegrity(boolean loginTable, int limit) {
    int checked = 0;
    try {
      // 1. 取最近 N 条并恢复时间正序，便于链式衔接校验
      List<Long> ids = new ArrayList<>();
      List<String> prevHashes = new ArrayList<>();
      List<String> rowHashes = new ArrayList<>();
      List<String> expectHashes = new ArrayList<>();
      if (loginTable) {
        List<SysLoginLog> rows =
            loginLogMapper.selectList(
                new LambdaQueryWrapper<SysLoginLog>()
                    .orderByDesc(SysLoginLog::getId)
                    .last("LIMIT " + limit));
        Collections.reverse(rows);
        for (SysLoginLog row : rows) {
          ids.add(row.getId());
          prevHashes.add(row.getPrevHash());
          rowHashes.add(row.getRowHash());
          expectHashes.add(sm3(row.getPrevHash(), loginPayload(row)));
        }
      } else {
        List<SysOperLog> rows =
            operLogMapper.selectList(
                new LambdaQueryWrapper<SysOperLog>()
                    .orderByDesc(SysOperLog::getId)
                    .last("LIMIT " + limit));
        Collections.reverse(rows);
        for (SysOperLog row : rows) {
          ids.add(row.getId());
          prevHashes.add(row.getPrevHash());
          rowHashes.add(row.getRowHash());
          expectHashes.add(sm3(row.getPrevHash(), operPayload(row)));
        }
      }
      checked = ids.size();
      // 2. 校验窗口内相邻行衔接与本行哈希重算
      for (int i = 0; i < ids.size(); i++) {
        if (i > 0 && !prevHashes.get(i).equals(rowHashes.get(i - 1))) {
          return new IntegrityResult(
              false, checked, (loginTable ? "登录" : "操作") + "日志第 " + ids.get(i) + " 行链断裂，疑似被篡改");
        }
        if (!expectHashes.get(i).equalsIgnoreCase(rowHashes.get(i))) {
          return new IntegrityResult(
              false, checked, (loginTable ? "登录" : "操作") + "日志第 " + ids.get(i) + " 行哈希不匹配，疑似被篡改");
        }
      }
      return new IntegrityResult(
          true, checked, (loginTable ? "登录" : "操作") + "日志链校验通过 " + checked + " 条");
    } catch (Exception ex) {
      // 3. 查询失败不得误报“完整”
      log.error("审计完整性巡检失败 login={}", loginTable, ex);
      return new IntegrityResult(false, checked, "审计日志查询失败：" + ex.getMessage());
    }
  }

  /** 结果名映射（导出/列表展示用）。 */
  public static String resultName(String result) {
    return switch (StrUtil.blankToDefault(result, "")) {
      case "success" -> "成功";
      case "fail" -> "失败";
      case "locked" -> "锁定";
      case "logout" -> "登出";
      default -> result;
    };
  }

  /** 取链上最新一行的 row_hash；空表返回空串。 */
  private String lastRowHash(boolean loginTable) {
    if (loginTable) {
      List<SysLoginLog> rows =
          loginLogMapper.selectList(
              new LambdaQueryWrapper<SysLoginLog>()
                  .select(SysLoginLog::getRowHash)
                  .orderByDesc(SysLoginLog::getId)
                  .last("LIMIT 1"));
      return rows.isEmpty() ? "" : StrUtil.blankToDefault(rows.getFirst().getRowHash(), "");
    }
    List<SysOperLog> rows =
        operLogMapper.selectList(
            new LambdaQueryWrapper<SysOperLog>()
                .select(SysOperLog::getRowHash)
                .orderByDesc(SysOperLog::getId)
                .last("LIMIT 1"));
    return rows.isEmpty() ? "" : StrUtil.blankToDefault(rows.getFirst().getRowHash(), "");
  }

  /** 登录日志链载荷。 */
  private String loginPayload(SysLoginLog row) {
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

  /** 操作日志链载荷。 */
  private String operPayload(SysOperLog row) {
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

  /** SM3(prevHash \n payload)。 */
  private String sm3(String prevHash, String payload) {
    return SmUtil.sm3(StrUtil.blankToDefault(prevHash, "") + "\n" + payload);
  }
}
