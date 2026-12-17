package io.github.jiangbyte.light.portal.modular.dict.controller;

import io.github.jiangbyte.light.common.audit.AuditLog;

import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.portal.modular.dict.result.DictByCodeResult;
import io.github.jiangbyte.light.portal.modular.dict.service.DictPublicService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字典接口。
 */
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
    @GetMapping("/by/code")
    public ApiResponse<DictByCodeResult> byCode(@RequestParam(name = "dict_code") String dictCode) {
        return ApiResponse.ok(dictPublicService.byCode(dictCode));
    }
}
