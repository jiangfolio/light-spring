package io.github.jiangbyte.light.system.trigger.http.file;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.file.IFileUploadApi;
import io.github.jiangbyte.light.system.api.file.result.FilePutPartResult;
import io.github.jiangbyte.light.system.api.file.param.FileUploadAbortParam;
import io.github.jiangbyte.light.system.api.file.param.FileUploadCompleteParam;
import io.github.jiangbyte.light.system.api.file.result.FileUploadCompleteResult;
import io.github.jiangbyte.light.system.api.file.param.FileUploadInitParam;
import io.github.jiangbyte.light.system.api.file.result.FileUploadInitResult;
import io.github.jiangbyte.light.system.api.file.param.FileUploadPartUrlParam;
import io.github.jiangbyte.light.system.api.file.result.FileUploadPartUrlResult;
import io.github.jiangbyte.light.system.api.file.result.FileUploadPartsResult;
import io.github.jiangbyte.light.system.cases.file.service.IFileUploadCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.shared.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

/**
 * 分片上传接口：init / abort / complete / part(PUT) / part/url / parts（契约对齐 admin）。
 */
@Tag(name = "分片上传接口：init / abort / complete / part(PUT) / part/url / parts（契约对齐 admin）")
@RestController
@RequestMapping("/api/v1/file/upload")
@RequiredArgsConstructor
@AuditLog(module = "文件")
public class FileUploadController implements IFileUploadApi {

    private final IFileUploadCase fileUploadCase;

    @SaCheckPermission(value = "system:file:upload", type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "init",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：init",
            failSummary = "文件：init失败：#{#safeError}")
    @Operation(summary = "初始化分片上传")
    @NoRepeat
    @PostMapping("/init")
    public Result<FileUploadInitResult> init(@RequestBody FileUploadInitParam req) {
        return Result.success(fileUploadCase.init(req));
    }

    @SaCheckPermission(value = "system:file:upload", type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "abort",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：abort",
            failSummary = "文件：abort失败：#{#safeError}")
    @Operation(summary = "取消分片上传")
    @NoRepeat
    @PostMapping("/abort")
    public Result<Void> abort(@RequestBody FileUploadAbortParam req) {
        fileUploadCase.abort(req);
        return Result.success();
    }

    @SaCheckPermission(value = "system:file:upload", type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "complete",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：complete",
            failSummary = "文件：complete失败：#{#safeError}")
    @Operation(summary = "完成分片上传")
    @NoRepeat
    @PostMapping("/complete")
    public Result<FileUploadCompleteResult> complete(@RequestBody FileUploadCompleteParam req) {
        return Result.success(fileUploadCase.complete(req));
    }

    @SaCheckPermission(value = "system:file:upload", type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "putPart",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：putPart",
            failSummary = "文件：putPart失败：#{#safeError}")
    @Operation(summary = "上传分片")
    @PutMapping("/part")
    public Result<FilePutPartResult> putPart(
            @Parameter(description = "对象键") @RequestParam(name = "object_key") String objectKey,
            @Parameter(description = "上传 ID") @RequestParam(name = "upload_id") String uploadId,
            @Parameter(description = "分片序号") @RequestParam(name = "part_number") String partNumber,
            @RequestBody byte[] body) {
        return Result.success(fileUploadCase.putPart(objectKey, uploadId, partNumber, body));
    }

    @SaCheckPermission(value = "system:file:upload", type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "partUrl",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：partUrl",
            failSummary = "文件：partUrl失败：#{#safeError}")
    @Operation(summary = "获取分片上传地址")
    @PostMapping("/part/url")
    public Result<FileUploadPartUrlResult> partUrl(@RequestBody FileUploadPartUrlParam req) {
        return Result.success(fileUploadCase.partUrl(req));
    }

    @SaCheckPermission(value = "system:file:upload", type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "parts",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：parts",
            failSummary = "文件：parts失败：#{#safeError}")
    @Operation(summary = "查询已上传分片")
    @GetMapping("/parts")
    public Result<FileUploadPartsResult> parts(
            @Parameter(description = "对象键") @RequestParam(name = "object_key") String objectKey,
            @Parameter(description = "上传 ID") @RequestParam(name = "upload_id") String uploadId) {
        return Result.success(fileUploadCase.listParts(objectKey, uploadId));
    }
}
