package io.github.jiangbyte.light.system.modular.audit.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditDtos.AuditIntegrityCheckQuery;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditDtos.AuditIntegrityCheckResp;
import io.github.jiangbyte.light.system.modular.audit.service.AuditIntegrityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 审计完整性巡检接口。 */
@RestController
@RequestMapping("/api/v1/audit/integrity")
@RequiredArgsConstructor
public class AuditIntegrityController {

  private final AuditIntegrityService auditIntegrityService;

  /** 审计-审计完整性巡检。 */
  @SaCheckPermission(Perm.SYSTEM_AUDIT_INTEGRITY)
  @GetMapping("/check")
  public ApiResponse<AuditIntegrityCheckResp> check(AuditIntegrityCheckQuery query) {
    return ApiResponse.ok(auditIntegrityService.check(query));
  }
}
