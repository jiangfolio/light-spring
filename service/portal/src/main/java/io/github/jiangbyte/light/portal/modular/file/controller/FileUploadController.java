package io.github.jiangbyte.light.portal.modular.file.controller;

import io.github.jiangbyte.light.common.auth.LoginTypes;
import io.github.jiangbyte.light.common.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.portal.modular.file.result.FilePutPartResult;
import io.github.jiangbyte.light.portal.modular.file.param.FileUploadAbortParam;
import io.github.jiangbyte.light.portal.modular.file.param.FileUploadCompleteParam;
import io.github.jiangbyte.light.portal.modular.file.result.FileUploadCompleteResult;
import io.github.jiangbyte.light.portal.modular.file.param.FileUploadInitParam;
import io.github.jiangbyte.light.portal.modular.file.result.FileUploadInitResult;
import io.github.jiangbyte.light.portal.modular.file.param.FileUploadPartUrlParam;
import io.github.jiangbyte.light.portal.modular.file.result.FileUploadPartUrlResult;
import io.github.jiangbyte.light.portal.modular.file.result.FileUploadPartsResult;
import io.github.jiangbyte.light.portal.modular.file.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 门户分片上传接口：init / abort / complete / part(PUT) / part/url / parts（均需登录）。
 */
@RestController
@RequestMapping("/api/v1/file/upload")
@SaCheckLogin(type = LoginTypes.PORTAL)
@RequiredArgsConstructor
@AuditLog(module = "文件")
public class FileUploadController {

    private final FileUploadService fileUploadService;

    /**
     * POST /api/v1/file/upload/init：初始化分片上传。
     */
    @AuditLog(
            module = "文件",
            name = "init",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：init",
            failSummary = "文件：init失败：#{#safeError}")
    @PostMapping("/init")
    public ApiResponse<FileUploadInitResult> init(@RequestBody FileUploadInitParam req) {
        return ApiResponse.ok(fileUploadService.init(req));
    }

    /**
     * POST /api/v1/file/upload/abort：取消分片上传。
     */
    @AuditLog(
            module = "文件",
            name = "abort",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：abort",
            failSummary = "文件：abort失败：#{#safeError}")
    @PostMapping("/abort")
    public ApiResponse<Void> abort(@RequestBody FileUploadAbortParam req) {
        fileUploadService.abort(req);
        return ApiResponse.ok();
    }

    /**
     * POST /api/v1/file/upload/complete：完成分片上传。
     */
    @AuditLog(
            module = "文件",
            name = "complete",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：complete",
            failSummary = "文件：complete失败：#{#safeError}")
    @PostMapping("/complete")
    public ApiResponse<FileUploadCompleteResult> complete(@RequestBody FileUploadCompleteParam req) {
        return ApiResponse.ok(fileUploadService.complete(req));
    }

    /**
     * PUT /api/v1/file/upload/part：直传分片（请求体为二进制）。
     */
    @AuditLog(
            module = "文件",
            name = "putPart",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：putPart",
            failSummary = "文件：putPart失败：#{#safeError}")
    @PutMapping("/part")
    public ApiResponse<FilePutPartResult> putPart(
            @RequestParam(name = "key") String key,
            @RequestParam(name = "upload_id") String uploadId,
            @RequestParam(name = "part_number") String partNumber,
            @RequestBody byte[] body) {
        return ApiResponse.ok(fileUploadService.putPart(key, uploadId, partNumber, body));
    }

    /**
     * POST /api/v1/file/upload/part/url：获取分片签名上传 URL。
     */
    @AuditLog(
            module = "文件",
            name = "partUrl",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：partUrl",
            failSummary = "文件：partUrl失败：#{#safeError}")
    @PostMapping("/part/url")
    public ApiResponse<FileUploadPartUrlResult> partUrl(@RequestBody FileUploadPartUrlParam req) {
        return ApiResponse.ok(fileUploadService.partUrl(req));
    }

    /**
     * GET /api/v1/file/upload/parts：已上传分片列表。
     */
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
        return ApiResponse.ok(fileUploadService.listParts(objectKey, uploadId));
    }
}
