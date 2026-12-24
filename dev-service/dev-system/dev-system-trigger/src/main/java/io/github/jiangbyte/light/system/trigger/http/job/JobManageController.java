package io.github.jiangbyte.light.system.trigger.http.job;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;
import io.github.jiangbyte.light.shared.core.norepeat.NoRepeat;
import io.github.jiangbyte.light.shared.core.response.IdParam;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.job.IJobManageApi;
import io.github.jiangbyte.light.system.api.job.param.JobCreateParam;
import io.github.jiangbyte.light.system.api.job.param.JobLogPageParam;
import io.github.jiangbyte.light.system.api.job.param.JobPageParam;
import io.github.jiangbyte.light.system.api.job.param.JobUpdateParam;
import io.github.jiangbyte.light.system.api.job.result.JobHandlerOptionResult;
import io.github.jiangbyte.light.system.api.job.result.JobLogResult;
import io.github.jiangbyte.light.system.api.job.result.JobResult;
import io.github.jiangbyte.light.system.cases.job.service.IJobManageCase;
import io.github.jiangbyte.light.system.domain.job.model.entity.JobEntity;
import io.github.jiangbyte.light.system.domain.job.model.entity.JobLogEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 定时任务管理接口。
 */
@Tag(name = "定时任务")
@RestController
@RequestMapping("/api/v1/job")
@RequiredArgsConstructor
@AuditLog(module = "定时任务")
public class JobManageController implements IJobManageApi {

    private final IJobManageCase jobManageCase;

    @Override
    @Operation(summary = "任务分页")
    @SaCheckPermission(value = "system:job:page", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "定时任务",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "定时任务：分页查询",
            failSummary = "定时任务：分页查询失败：#{#safeError}")
    @GetMapping("/page")
    public Result<Page<JobResult>> page(JobPageParam query, Page<JobResult> page) {
        JobPageParam q = query == null ? new JobPageParam() : query;
        Page<JobEntity> source = jobManageCase.page(page, q.getCode(), q.getName(), q.getJobStatus());
        Page<JobResult> target = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        target.setRecords(source.getRecords().stream().map(r -> BeanUtil.toBean(r, JobResult.class)).toList());
        return Result.success(target);
    }

    @Override
    @Operation(summary = "任务详情")
    @SaCheckPermission(value = "system:job:detail", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "定时任务",
            name = "详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "定时任务：详情",
            failSummary = "定时任务：详情失败：#{#safeError}")
    @GetMapping("/detail")
    public Result<JobResult> detail(IdParam query) {
        return Result.success(BeanUtil.toBean(jobManageCase.detail(query == null ? null : query.getId()), JobResult.class));
    }

    @Override
    @Operation(summary = "已注册执行器选项")
    @SaCheckPermission(value = "system:job:options", type = LoginTypes.SYSTEM)
    @GetMapping("/handler/options")
    public Result<List<JobHandlerOptionResult>> handlerOptions() {
        List<JobHandlerOptionResult> items = new ArrayList<>();
        for (String code : jobManageCase.handlerCodes()) {
            JobHandlerOptionResult item = new JobHandlerOptionResult();
            item.setHandlerCode(code);
            items.add(item);
        }
        return Result.success(items);
    }

    @Override
    @Operation(summary = "创建任务")
    @SaCheckPermission(value = "system:job:create", type = LoginTypes.SYSTEM)
    @NoRepeat
    @AuditLog(
            module = "定时任务",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "定时任务：创建",
            failSummary = "定时任务：创建失败：#{#safeError}")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Valid JobCreateParam req) {
        jobManageCase.create(
                req.getCode(), req.getName(), req.getHandlerCode(), req.getCronExpression(), req.getExtJson());
        return Result.success();
    }

    @Override
    @Operation(summary = "更新任务")
    @SaCheckPermission(value = "system:job:update", type = LoginTypes.SYSTEM)
    @NoRepeat
    @AuditLog(
            module = "定时任务",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "定时任务：修改",
            failSummary = "定时任务：修改失败：#{#safeError}")
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Valid JobUpdateParam req) {
        jobManageCase.update(
                req.getId(), req.getName(), req.getHandlerCode(), req.getCronExpression(), req.getExtJson());
        return Result.success();
    }

    @Override
    @Operation(summary = "删除任务")
    @SaCheckPermission(value = "system:job:delete", type = LoginTypes.SYSTEM)
    @NoRepeat
    @AuditLog(
            module = "定时任务",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "定时任务：删除",
            failSummary = "定时任务：删除失败：#{#safeError}")
    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody @Valid IdParam req) {
        jobManageCase.delete(req.getId());
        return Result.success();
    }

    @Override
    @Operation(summary = "启动任务")
    @SaCheckPermission(value = "system:job:start", type = LoginTypes.SYSTEM)
    @NoRepeat
    @AuditLog(
            module = "定时任务",
            name = "启动",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "定时任务：启动",
            failSummary = "定时任务：启动失败：#{#safeError}")
    @PostMapping("/start")
    public Result<Void> start(@RequestBody @Valid IdParam req) {
        jobManageCase.start(req.getId());
        return Result.success();
    }

    @Override
    @Operation(summary = "停止任务")
    @SaCheckPermission(value = "system:job:stop", type = LoginTypes.SYSTEM)
    @NoRepeat
    @AuditLog(
            module = "定时任务",
            name = "停止",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "定时任务：停止",
            failSummary = "定时任务：停止失败：#{#safeError}")
    @PostMapping("/stop")
    public Result<Void> stop(@RequestBody @Valid IdParam req) {
        jobManageCase.stop(req.getId());
        return Result.success();
    }

    @Override
    @Operation(summary = "立即执行")
    @SaCheckPermission(value = "system:job:run_now", type = LoginTypes.SYSTEM)
    @NoRepeat
    @AuditLog(
            module = "定时任务",
            name = "立即执行",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "定时任务：立即执行",
            failSummary = "定时任务：立即执行失败：#{#safeError}")
    @PostMapping("/run_now")
    public Result<Void> runNow(@RequestBody @Valid IdParam req) {
        jobManageCase.runNow(req.getId());
        return Result.success();
    }

    @Override
    @Operation(summary = "执行记录分页")
    @SaCheckPermission(value = "system:job:log_page", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "定时任务",
            name = "执行记录分页",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "定时任务：执行记录分页",
            failSummary = "定时任务：执行记录分页失败：#{#safeError}")
    @GetMapping("/log/page")
    public Result<Page<JobLogResult>> logPage(JobLogPageParam query, Page<JobLogResult> page) {
        JobLogPageParam q = query == null ? new JobLogPageParam() : query;
        Page<JobLogEntity> source =
                jobManageCase.logPage(page, q.getJobId(), q.getTriggerType(), q.getRunStatus());
        Page<JobLogResult> target = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        target.setRecords(source.getRecords().stream().map(r -> BeanUtil.toBean(r, JobLogResult.class)).toList());
        return Result.success(target);
    }
}
