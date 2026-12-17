package io.github.jiangbyte.light.system.modular.dict.controller;

import io.github.jiangbyte.light.common.auth.LoginTypes;
import io.github.jiangbyte.light.common.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdsParam;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.dict.param.DictDetailParam;
import io.github.jiangbyte.light.system.modular.dict.result.DictResult;
import io.github.jiangbyte.light.system.modular.dict.param.DictItemCreateParam;
import io.github.jiangbyte.light.system.modular.dict.param.DictItemPageParam;
import io.github.jiangbyte.light.system.modular.dict.param.DictItemUpdateParam;
import io.github.jiangbyte.light.system.modular.dict.service.DictItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字典项管理接口。
 */
@RestController
@RequestMapping("/api/v1/dict/item")
@RequiredArgsConstructor
@AuditLog(module = "字典")
public class DictItemController {

    private final DictItemService dictItemService;

    /**
     * 字典-创建（项）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_DICT_CREATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "字典",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "字典：创建",
            failSummary = "字典：创建失败：#{#safeError}")
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid DictItemCreateParam req) {
        dictItemService.create(req);
        return ApiResponse.ok();
    }

    /**
     * 字典-删除（项）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_DICT_DELETE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "字典",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "字典：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "字典：删除失败：#{#safeError}")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        dictItemService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 字典-详情（项）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_DICT_DETAIL, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "字典",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "字典：查询详情",
            failSummary = "字典：查询详情失败：#{#safeError}")
    @GetMapping("/detail")
    public ApiResponse<DictResult> detail(DictDetailParam query) {
        return ApiResponse.ok(dictItemService.detail(query));
    }

    /**
     * 字典-分页列表（项）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_DICT_PAGE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "字典",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "字典：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "字典：分页查询失败：#{#safeError}")
    @GetMapping("/page")
    public ApiResponse<Page<DictResult>> page(DictItemPageParam query, Page<DictResult> page) {
        return ApiResponse.ok(dictItemService.page(page, query));
    }

    /**
     * 字典-更新（项）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_DICT_UPDATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "字典",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "字典：修改",
            failSummary = "字典：修改失败：#{#safeError}")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid DictItemUpdateParam req) {
        dictItemService.update(req);
        return ApiResponse.ok();
    }
}
