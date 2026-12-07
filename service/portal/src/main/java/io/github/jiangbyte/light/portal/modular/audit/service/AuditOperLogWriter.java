package io.github.jiangbyte.light.portal.modular.audit.service;

import cn.hutool.core.util.HexUtil;
import io.github.jiangbyte.light.portal.modular.audit.entity.SysOperLog;
import io.github.jiangbyte.light.portal.modular.audit.mapper.SysOperLogMapper;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.crypto.digests.SM3Digest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 操作审计写入器：独立短事务 + SM3 链式哈希（prev_hash → row_hash）， 链尖用 FOR UPDATE 锁防并发断链；与 gozero 端 sys_oper_log
 * 同表同链法。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditOperLogWriter {

  private final SysOperLogMapper sysOperLogMapper;

  /** 组装链式哈希并落库；独立事务，审计失败不影响业务结果。 */
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void write(SysOperLog row) {
    // 1. 锁链尖取 prev；查询失败不写空 prev 断链
    String prev = sysOperLogMapper.selectLastRowHashForUpdate();
    row.setPrevHash(prev == null ? "" : prev);
    // 2. 本行
    // SM3：userId|username|module|action|method|path|reqBody|ip|latencyMs|result|message|prevHash
    row.setRowHash(
        sm3Hex(
            String.join(
                "|",
                String.valueOf(row.getUserId() == null ? 0L : row.getUserId()),
                nullToEmpty(row.getUsername()),
                nullToEmpty(row.getModule()),
                nullToEmpty(row.getAction()),
                nullToEmpty(row.getMethod()),
                nullToEmpty(row.getPath()),
                nullToEmpty(row.getReqBody()),
                nullToEmpty(row.getIp()),
                String.valueOf(row.getLatencyMs() == null ? 0 : row.getLatencyMs()),
                nullToEmpty(row.getResult()),
                nullToEmpty(row.getMessage()),
                row.getPrevHash())));
    // 3. 插入本行（链延伸）
    sysOperLogMapper.insert(row);
  }

  /** SM3 摘要，小写十六进制输出。 */
  private static String sm3Hex(String text) {
    byte[] input = text.getBytes(StandardCharsets.UTF_8);
    SM3Digest digest = new SM3Digest();
    digest.update(input, 0, input.length);
    byte[] out = new byte[digest.getDigestSize()];
    digest.doFinal(out, 0);
    return HexUtil.encodeHexStr(out);
  }

  private static String nullToEmpty(String value) {
    return value == null ? "" : value;
  }
}
