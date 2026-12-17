package io.github.jiangbyte.light.system.trigger.http.notice;

import io.github.jiangbyte.light.types.auth.LoginTypes;
import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.notice.INoticeApi;
import io.github.jiangbyte.light.system.api.notice.param.NoticeCreateParam;
import io.github.jiangbyte.light.system.api.notice.param.NoticeDetailParam;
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

/**
 * 通知公告管理接口。
 */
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
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_CREATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "公告：创建",
            failSummary = "公告：创建失败：#{#safeError}")
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid NoticeCreateParam req) {
        noticeCase.create(
                req.getTitle(),
                req.getContent(),
                req.getType(),
                req.getSide(),
                req.getSort(),
                req.getRemark());
        return ApiResponse.ok();
    }

    /**
     * 公告-删除。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_DELETE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "公告：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "公告：删除失败：#{#safeError}")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        noticeCase.delete(req.getIds());
        return ApiResponse.ok();
    }

    /**
     * 公告-详情。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_DETAIL, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "公告：查询详情",
            failSummary = "公告：查询详情失败：#{#safeError}")
    @GetMapping("/detail")
    public ApiResponse<NoticeResult> detail(NoticeDetailParam query) {
        return ApiResponse.ok(BeanUtil.toBean(noticeCase.detail(query.getId()), NoticeResult.class));
    }

    /**
     * 公告-分页列表。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_PAGE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "公告：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "公告：分页查询失败：#{#safeError}")
    @GetMapping("/page")
    public ApiResponse<Page<NoticeResult>> page(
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
        return ApiResponse.ok(target);
    }

    /**
     * 公告-更新。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_UPDATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "公告：修改",
            failSummary = "公告：修改失败：#{#safeError}")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid NoticeUpdateParam req) {
        noticeCase.update(
                req.getId(),
                req.getTitle(),
                req.getContent(),
                req.getType(),
                req.getStatus(),
                req.getSide(),
                req.getSort(),
                req.getRemark());
        return ApiResponse.ok();
    }
}
