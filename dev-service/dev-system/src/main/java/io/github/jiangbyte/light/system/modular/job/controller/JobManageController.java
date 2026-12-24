package io.github.jiangbyte.light.system.modular.job.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.core.LoginTypes;
import io.github.jiangbyte.light.common.core.audit.AuditLog;
import io.github.jiangbyte.light.common.core.norepeat.NoRepeat;
import io.github.jiangbyte.light.common.core.response.IdParam;
import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.system.modular.job.param.JobCreateParam;
import io.github.jiangbyte.light.system.modular.job.param.JobLogPageParam;
import io.github.jiangbyte.light.system.modular.job.param.JobPageParam;
import io.github.jiangbyte.light.system.modular.job.param.JobUpdateParam;
import io.github.jiangbyte.light.system.modular.job.result.JobHandlerOptionResult;
import io.github.jiangbyte.light.system.modular.job.result.JobLogResult;
import io.github.jiangbyte.light.system.modular.job.result.JobResult;
import io.github.jiangbyte.light.system.modular.job.service.JobManageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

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
public class JobManageController {

    private final JobManageService jobManageService;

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
        return Result.success(jobManageService.page(page, query));
    }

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
        return Result.success(jobManageService.detail(query));
    }

    @Operation(summary = "已注册执行器选项")
    @SaCheckPermission(value = "system:job:options", type = LoginTypes.SYSTEM)
    @GetMapping("/handler/options")
    public Result<List<JobHandlerOptionResult>> handlerOptions() {
        return Result.success(jobManageService.handlerOptions());
    }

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
        jobManageService.create(req);
        return Result.success();
    }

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
        jobManageService.update(req);
        return Result.success();
    }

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
        jobManageService.delete(req);
        return Result.success();
    }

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
        jobManageService.start(req);
        return Result.success();
    }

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
        jobManageService.stop(req);
        return Result.success();
    }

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
        jobManageService.runNow(req);
        return Result.success();
    }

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
        return Result.success(jobManageService.logPage(page, query));
    }
}
