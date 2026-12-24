package io.github.jiangbyte.light.system.trigger.http.dict;

import io.github.jiangbyte.light.shared.core.response.IdParam;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.shared.core.response.IdsParam;
import io.github.jiangbyte.light.system.api.dict.IDictItemApi;
import io.github.jiangbyte.light.system.api.dict.result.DictResult;
import io.github.jiangbyte.light.system.api.dict.param.DictItemCreateParam;
import io.github.jiangbyte.light.system.api.dict.param.DictItemPageParam;
import io.github.jiangbyte.light.system.api.dict.param.DictItemUpdateParam;
import io.github.jiangbyte.light.system.cases.dict.service.IDictItemCase;
import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.shared.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 字典项管理接口。
 */
@Tag(name = "字典项管理接口")
@RestController
@RequestMapping("/api/v1/dict/item")
@RequiredArgsConstructor
@AuditLog(module = "字典")
public class DictItemController implements IDictItemApi {

    private final IDictItemCase dictItemCase;

    /**
     * 字典-创建（项）。
     */
    @Override
    @SaCheckPermission(value = "system:dict:create", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "字典",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "字典：创建",
            failSummary = "字典：创建失败：#{#safeError}")
    @Operation(summary = "字典-创建（项）")
    @NoRepeat
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Valid DictItemCreateParam req) {
        dictItemCase.createItem(
                req.getParentId(),
                req.getLabel(),
                req.getValue(),
                req.getSort(),
                req.getStatus(),
                req.getRemark());
        return Result.success();
    }

    /**
     * 字典-删除（项）。
     */
    @Override
    @SaCheckPermission(value = "system:dict:delete", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "字典",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "字典：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "字典：删除失败：#{#safeError}")
    @Operation(summary = "字典-删除（项）")
    @NoRepeat
    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody @Valid IdsParam req) {
        dictItemCase.deleteItems(req.getIds());
        return Result.success();
    }

    /**
     * 字典-详情（项）。
     */
    @Override
    @SaCheckPermission(value = "system:dict:detail", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "字典",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "字典：查询详情",
            failSummary = "字典：查询详情失败：#{#safeError}")
    @Operation(summary = "字典-详情（项）")
    @GetMapping("/detail")
    public Result<DictResult> detail(IdParam query) {
        return Result.success(BeanUtil.toBean(dictItemCase.getItem(query.getId()), DictResult.class));
    }

    /**
     * 字典-分页列表（项）。
     */
    @Override
    @SaCheckPermission(value = "system:dict:page", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "字典",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "字典：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "字典：分页查询失败：#{#safeError}")
    @Operation(summary = "字典-分页列表（项）")
    @GetMapping("/page")
    public Result<Page<DictResult>> page(
            DictItemPageParam query, Page<DictResult> page) {
        Page<DictEntity> result =
                dictItemCase.pageItems(
                        page,
                        query.getParentId(),
                        query.getLabel(),
                        query.getValue(),
                        query.getStatus());
        Page target = BeanUtil.toBean(result, Page.class);
        target.setRecords(result.getRecords().stream().map(row -> BeanUtil.toBean(row, DictResult.class)).toList());
        return Result.success(target);
    }

    /**
     * 字典-更新（项）。
     */
    @Override
    @SaCheckPermission(value = "system:dict:update", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "字典",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "字典：修改",
            failSummary = "字典：修改失败：#{#safeError}")
    @Operation(summary = "字典-更新（项）")
    @NoRepeat
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Valid DictItemUpdateParam req) {
        dictItemCase.updateItem(
                req.getId(),
                req.getLabel(),
                req.getValue(),
                req.getSort(),
                req.getStatus(),
                req.getRemark());
        return Result.success();
    }
}
