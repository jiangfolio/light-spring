package io.github.jiangbyte.light.system.trigger.http.file;

import io.github.jiangbyte.light.types.auth.LoginTypes;
import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.types.perm.Perm;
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

/**
 * 分片上传接口：init / abort / complete / part(PUT) / part/url / parts（契约对齐 admin）。
 */
@RestController
@RequestMapping("/api/v1/file/upload")
@RequiredArgsConstructor
@AuditLog(module = "文件")
public class FileUploadController implements IFileUploadApi {

    private final IFileUploadCase fileUploadCase;

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "init",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：init",
            failSummary = "文件：init失败：#{#safeError}")
    @PostMapping("/init")
    public ApiResponse<FileUploadInitResult> init(@RequestBody FileUploadInitParam req) {
        return ApiResponse.ok(fileUploadCase.init(req));
    }

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "abort",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：abort",
            failSummary = "文件：abort失败：#{#safeError}")
    @PostMapping("/abort")
    public ApiResponse<Void> abort(@RequestBody FileUploadAbortParam req) {
        fileUploadCase.abort(req);
        return ApiResponse.ok();
    }

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "complete",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：complete",
            failSummary = "文件：complete失败：#{#safeError}")
    @PostMapping("/complete")
    public ApiResponse<FileUploadCompleteResult> complete(@RequestBody FileUploadCompleteParam req) {
        return ApiResponse.ok(fileUploadCase.complete(req));
    }

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "putPart",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：putPart",
            failSummary = "文件：putPart失败：#{#safeError}")
    @PutMapping("/part")
    public ApiResponse<FilePutPartResult> putPart(
            @RequestParam(name = "object_key") String objectKey,
            @RequestParam(name = "upload_id") String uploadId,
            @RequestParam(name = "part_number") String partNumber,
            @RequestBody byte[] body) {
        return ApiResponse.ok(fileUploadCase.putPart(objectKey, uploadId, partNumber, body));
    }

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "partUrl",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：partUrl",
            failSummary = "文件：partUrl失败：#{#safeError}")
    @PostMapping("/part/url")
    public ApiResponse<FileUploadPartUrlResult> partUrl(@RequestBody FileUploadPartUrlParam req) {
        return ApiResponse.ok(fileUploadCase.partUrl(req));
    }

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "parts",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：parts",
            failSummary = "文件：parts失败：#{#safeError}")
    @GetMapping("/parts")
    public ApiResponse<FileUploadPartsResult> parts(
            @RequestParam(name = "object_key") String objectKey,
            @RequestParam(name = "upload_id") String uploadId) {
        return ApiResponse.ok(fileUploadCase.listParts(objectKey, uploadId));
    }
}
