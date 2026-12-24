package io.github.jiangbyte.light.system.modular.dict.controller;

import io.github.jiangbyte.light.common.core.response.IdParam;

import io.github.jiangbyte.light.common.core.LoginTypes;
import io.github.jiangbyte.light.common.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.common.core.response.IdsParam;
import io.github.jiangbyte.light.system.modular.dict.result.DictResult;
import io.github.jiangbyte.light.system.modular.dict.param.DictTypeCreateParam;
import io.github.jiangbyte.light.system.modular.dict.param.DictTypePageParam;
import io.github.jiangbyte.light.system.modular.dict.param.DictTypeUpdateParam;
import io.github.jiangbyte.light.system.modular.dict.service.DictTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.common.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 字典类型管理接口。
 */
@Tag(name = "字典类型管理接口")
@RestController
@RequestMapping("/api/v1/dict/type")
@RequiredArgsConstructor
@AuditLog(module = "字典")
public class DictTypeController {

    private final DictTypeService dictTypeService;

    /**
     * 字典-创建（类型）。
     */
    @SaCheckPermission(value = "system:dict:create", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "字典",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "字典：创建",
            failSummary = "字典：创建失败：#{#safeError}")
    @Operation(summary = "字典-创建（类型）")
    @NoRepeat
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Valid DictTypeCreateParam req) {
        dictTypeService.create(req);
        return Result.success();
    }

    /**
     * 字典-删除（类型）。
     */
    @SaCheckPermission(value = "system:dict:delete", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "字典",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "字典：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "字典：删除失败：#{#safeError}")
    @Operation(summary = "字典-删除（类型）")
    @NoRepeat
    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody @Valid IdsParam req) {
        dictTypeService.delete(req);
        return Result.success();
    }

    /**
     * 字典-详情（类型）。
     */
    @SaCheckPermission(value = "system:dict:detail", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "字典",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "字典：查询详情",
            failSummary = "字典：查询详情失败：#{#safeError}")
    @Operation(summary = "字典-详情（类型）")
    @GetMapping("/detail")
    public Result<DictResult> detail(IdParam query) {
        return Result.success(dictTypeService.detail(query));
    }

    /**
     * 字典-分页列表（类型）。
     */
    @SaCheckPermission(value = "system:dict:page", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "字典",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "字典：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "字典：分页查询失败：#{#safeError}")
    @Operation(summary = "字典-分页列表（类型）")
    @GetMapping("/page")
    public Result<Page<DictResult>> page(DictTypePageParam query, Page<DictResult> page) {
        return Result.success(dictTypeService.page(page, query));
    }

    /**
     * 字典-更新（类型）。
     */
    @SaCheckPermission(value = "system:dict:update", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "字典",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "字典：修改",
            failSummary = "字典：修改失败：#{#safeError}")
    @Operation(summary = "字典-更新（类型）")
    @NoRepeat
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Valid DictTypeUpdateParam req) {
        dictTypeService.update(req);
        return Result.success();
    }
}
