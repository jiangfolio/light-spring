package io.github.jiangbyte.light.portal.trigger.http.dict;

import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.portal.api.dict.IDictPublicApi;
import io.github.jiangbyte.light.portal.api.dict.result.DictByCodeItemResult;
import io.github.jiangbyte.light.portal.api.dict.result.DictByCodeResult;
import io.github.jiangbyte.light.portal.cases.dict.service.IDictPublicCase;
import io.github.jiangbyte.light.shared.core.response.Result;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

/**
 * 字典接口（只读）。
 */
@Tag(name = "字典接口（只读）")
@RestController
@RequestMapping("/api/v1/dict")
@RequiredArgsConstructor
@AuditLog(module = "字典")
public class DictPublicController implements IDictPublicApi {

    private final IDictPublicCase dictPublicCase;

    /**
     * GET /api/v1/dict/by/code：按编码查询字典选项（无需登录）。
     */
    @Override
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
        List<DictByCodeItemResult> items =
                dictPublicCase.listEnabledByCode(dictCode).stream()
                        .map(row -> BeanUtil.toBean(row, DictByCodeItemResult.class))
                        .toList();
        DictByCodeResult resp = new DictByCodeResult();
        resp.setItems(items);
        return Result.success(resp);
    }
}
