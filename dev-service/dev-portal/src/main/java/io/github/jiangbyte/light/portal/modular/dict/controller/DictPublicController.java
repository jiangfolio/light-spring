package io.github.jiangbyte.light.portal.modular.dict.controller;

import io.github.jiangbyte.light.common.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.portal.modular.dict.result.DictByCodeResult;
import io.github.jiangbyte.light.portal.modular.dict.service.DictPublicService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

/**
 * 字典接口。
 */
@Tag(name = "字典接口")
@RestController
@RequestMapping("/api/v1/dict")
@RequiredArgsConstructor
@AuditLog(module = "字典")
public class DictPublicController {

    private final DictPublicService dictPublicService;

    /**
     * GET /api/v1/dict/by/code：按编码查询字典选项（无需登录）。
     */
    @SaIgnore
    @AuditLog(
            module = "字典",
            name = "byCode",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "字典：byCode",
            failSummary = "字典：byCode失败：#{#safeError}")
    @Operation(summary = "按编码查询字典选项（无需登录）")
    @GetMapping("/by/code")
    public Result<DictByCodeResult> byCode(@Parameter(description = "字典编码") @RequestParam(name = "dict_code") String dictCode) {
        return Result.success(dictPublicService.byCode(dictCode));
    }
}
