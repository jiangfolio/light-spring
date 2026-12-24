package io.github.jiangbyte.light.portal.trigger.http.file;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.portal.api.file.IFileUploadApi;
import io.github.jiangbyte.light.portal.api.file.result.FilePutPartResult;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadAbortParam;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadCompleteParam;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadCompleteResult;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadInitParam;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadInitResult;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadPartUrlParam;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadPartUrlResult;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadPartsResult;
import io.github.jiangbyte.light.portal.cases.file.service.IFileUploadCase;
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
 * 门户分片上传接口：init / abort / complete / part(PUT) / part/url / parts（均需登录）。
 */
@Tag(name = "门户分片上传接口：init / abort / complete / part(PUT) / part/url / parts（均需登录）")
@RestController
@RequestMapping("/api/v1/file/upload")
@SaCheckLogin(type = LoginTypes.PORTAL)
@RequiredArgsConstructor
@AuditLog(module = "文件")
public class FileUploadController implements IFileUploadApi {

    private final IFileUploadCase fileUploadCase;

    /**
     * POST /api/v1/file/upload/init：初始化分片上传。
     */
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

    /**
     * POST /api/v1/file/upload/abort：取消分片上传。
     */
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

    /**
     * POST /api/v1/file/upload/complete：完成分片上传。
     */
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

    /**
     * PUT /api/v1/file/upload/part：直传分片（请求体为二进制）。
     */
    @Override
    @AuditLog(
            module = "文件",
            name = "putPart",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：putPart",
            failSummary = "文件：putPart失败：#{#safeError}")
    @Operation(summary = "直传分片（请求体为二进制）")
    @PutMapping("/part")
    public Result<FilePutPartResult> putPart(
            @Parameter(description = "对象键") @RequestParam(name = "key") String key,
            @Parameter(description = "上传 ID") @RequestParam(name = "upload_id") String uploadId,
            @Parameter(description = "分片序号") @RequestParam(name = "part_number") String partNumber,
            @RequestBody byte[] body) {
        return Result.success(fileUploadCase.putPart(key, uploadId, partNumber, body));
    }

    /**
     * POST /api/v1/file/upload/part/url：获取分片签名上传 URL。
     */
    @Override
    @AuditLog(
            module = "文件",
            name = "partUrl",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：partUrl",
            failSummary = "文件：partUrl失败：#{#safeError}")
    @Operation(summary = "获取分片签名上传 URL")
    @PostMapping("/part/url")
    public Result<FileUploadPartUrlResult> partUrl(@RequestBody FileUploadPartUrlParam req) {
        return Result.success(fileUploadCase.partUrl(req));
    }

    /**
     * GET /api/v1/file/upload/parts：已上传分片列表。
     */
    @Override
    @AuditLog(
            module = "文件",
            name = "parts",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：parts",
            failSummary = "文件：parts失败：#{#safeError}")
    @Operation(summary = "已上传分片列表")
    @GetMapping("/parts")
    public Result<FileUploadPartsResult> parts(
            @Parameter(description = "对象键") @RequestParam(name = "object_key") String objectKey,
            @Parameter(description = "上传 ID") @RequestParam(name = "upload_id") String uploadId) {
        return Result.success(fileUploadCase.listParts(objectKey, uploadId));
    }
}
