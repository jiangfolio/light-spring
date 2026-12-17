package io.github.jiangbyte.light.system.modular.dict.controller;

import io.github.jiangbyte.light.common.audit.AuditLog;

import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.modular.dict.param.DictByCodeParam;
import io.github.jiangbyte.light.system.modular.dict.result.DictByCodeResult;
import io.github.jiangbyte.light.system.modular.dict.service.DictCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字典选项接口（登录即可，供下拉场景取枚举项）。
 */
@RestController
@RequestMapping("/api/v1/dict")
@RequiredArgsConstructor
@AuditLog(module = "字典")
public class DictCodeController {

    private final DictCodeService dictCodeService;

    /**
     * 字典-按编码查询。
     */
    @AuditLog(
            module = "字典",
            name = "byCode",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "字典：byCode",
            failSummary = "字典：byCode失败：#{#safeError}")
    @GetMapping("/by/code")
    public ApiResponse<DictByCodeResult> byCode(DictByCodeParam query) {
        return ApiResponse.ok(dictCodeService.byCode(query));
    }
}
