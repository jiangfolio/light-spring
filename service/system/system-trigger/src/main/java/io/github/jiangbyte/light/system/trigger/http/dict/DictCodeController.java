package io.github.jiangbyte.light.system.trigger.http.dict;

import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.api.dict.result.DictByCodeItemResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.api.dict.IDictCodeApi;
import io.github.jiangbyte.light.system.api.dict.param.DictByCodeParam;
import io.github.jiangbyte.light.system.api.dict.result.DictByCodeResult;
import io.github.jiangbyte.light.system.cases.dict.service.IDictCodeCase;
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
public class DictCodeController implements IDictCodeApi {

    private final IDictCodeCase dictCodeCase;

    /**
     * 字典-按编码查询。
     */
    @Override
    @AuditLog(
            module = "字典",
            name = "byCode",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "字典：byCode",
            failSummary = "字典：byCode失败：#{#safeError}")
    @GetMapping("/by/code")
    public ApiResponse<DictByCodeResult> byCode(DictByCodeParam query) {
        DictByCodeResult resp = new DictByCodeResult();
        resp.setItems(
                dictCodeCase.listEnabledItems(query.getDict_code()).stream()
                        .map(row -> BeanUtil.toBean(row, DictByCodeItemResult.class))
                        .toList());
        return ApiResponse.ok(resp);
    }
}
