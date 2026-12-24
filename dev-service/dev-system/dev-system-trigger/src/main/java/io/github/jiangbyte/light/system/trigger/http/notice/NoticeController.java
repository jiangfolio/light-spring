package io.github.jiangbyte.light.system.trigger.http.notice;

import io.github.jiangbyte.light.shared.core.response.IdParam;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.shared.core.response.IdsParam;
import io.github.jiangbyte.light.system.api.notice.INoticeApi;
import io.github.jiangbyte.light.system.api.notice.param.NoticeCreateParam;
import io.github.jiangbyte.light.system.api.notice.result.NoticeResult;
import io.github.jiangbyte.light.system.api.notice.param.NoticePageParam;
import io.github.jiangbyte.light.system.api.notice.param.NoticeUpdateParam;
import io.github.jiangbyte.light.system.cases.notice.service.INoticeCase;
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
 * 通知公告管理接口。
 */
@Tag(name = "通知公告管理接口")
@RestController
@RequestMapping("/api/v1/notice")
@RequiredArgsConstructor
@AuditLog(module = "公告")
public class NoticeController implements INoticeApi {

    private final INoticeCase noticeCase;

    /**
     * 公告-创建。
     */
    @Override
    @SaCheckPermission(value = "system:notice:create", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "公告：创建",
            failSummary = "公告：创建失败：#{#safeError}")
    @Operation(summary = "公告-创建")
    @NoRepeat
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Valid NoticeCreateParam req) {
        noticeCase.create(
                req.getTitle(),
                req.getContent(),
                req.getType(),
                req.getSide(),
                req.getSort(),
                req.getRemark());
        return Result.success();
    }

    /**
     * 公告-删除。
     */
    @Override
    @SaCheckPermission(value = "system:notice:delete", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "公告：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "公告：删除失败：#{#safeError}")
    @Operation(summary = "公告-删除")
    @NoRepeat
    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody @Valid IdsParam req) {
        noticeCase.delete(req.getIds());
        return Result.success();
    }

    /**
     * 公告-详情。
     */
    @Override
    @SaCheckPermission(value = "system:notice:detail", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "公告：查询详情",
            failSummary = "公告：查询详情失败：#{#safeError}")
    @Operation(summary = "公告-详情")
    @GetMapping("/detail")
    public Result<NoticeResult> detail(IdParam query) {
        return Result.success(BeanUtil.toBean(noticeCase.detail(query.getId()), NoticeResult.class));
    }

    /**
     * 公告-分页列表。
     */
    @Override
    @SaCheckPermission(value = "system:notice:page", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "公告：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "公告：分页查询失败：#{#safeError}")
    @Operation(summary = "公告-分页列表")
    @GetMapping("/page")
    public Result<Page<NoticeResult>> page(
            NoticePageParam query, Page<NoticeResult> page) {
        Page<io.github.jiangbyte.light.system.domain.notice.model.entity.NoticeEntity> source =
                noticeCase.page(
                        page,
                        query.getSide(),
                        query.getTitle(),
                        query.getType(),
                        query.getStatus());
        Page target = BeanUtil.toBean(source, Page.class);
        target.setRecords(source.getRecords().stream().map(row -> BeanUtil.toBean(row, NoticeResult.class)).toList());
        return Result.success(target);
    }

    /**
     * 公告-更新。
     */
    @Override
    @SaCheckPermission(value = "system:notice:update", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "公告：修改",
            failSummary = "公告：修改失败：#{#safeError}")
    @Operation(summary = "公告-更新")
    @NoRepeat
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Valid NoticeUpdateParam req) {
        noticeCase.update(
                req.getId(),
                req.getTitle(),
                req.getContent(),
                req.getType(),
                req.getStatus(),
                req.getSide(),
                req.getSort(),
                req.getRemark());
        return Result.success();
    }
}
