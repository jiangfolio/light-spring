package io.github.jiangbyte.light.system.modular.dict.controller;

import io.github.jiangbyte.light.common.core.audit.AuditLog;

import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.system.modular.dict.param.DictByCodeParam;
import io.github.jiangbyte.light.system.modular.dict.result.DictByCodeResult;
import io.github.jiangbyte.light.system.modular.dict.service.DictCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 字典选项接口（登录即可，供下拉场景取枚举项）。
 */
@Tag(name = "字典选项接口（登录即可，供下拉场景取枚举项）")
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
    @Operation(summary = "字典-按编码查询")
    @GetMapping("/by/code")
    public Result<DictByCodeResult> byCode(DictByCodeParam query) {
        return Result.success(dictCodeService.byCode(query));
    }
}
