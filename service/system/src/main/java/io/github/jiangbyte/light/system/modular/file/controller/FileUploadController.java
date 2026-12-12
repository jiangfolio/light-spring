package io.github.jiangbyte.light.system.modular.file.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.file.dto.FilePutPartResp;
import io.github.jiangbyte.light.system.modular.file.dto.FileUploadAbortReq;
import io.github.jiangbyte.light.system.modular.file.dto.FileUploadCompleteReq;
import io.github.jiangbyte.light.system.modular.file.dto.FileUploadCompleteResp;
import io.github.jiangbyte.light.system.modular.file.dto.FileUploadInitReq;
import io.github.jiangbyte.light.system.modular.file.dto.FileUploadInitResp;
import io.github.jiangbyte.light.system.modular.file.dto.FileUploadPartUrlReq;
import io.github.jiangbyte.light.system.modular.file.dto.FileUploadPartUrlResp;
import io.github.jiangbyte.light.system.modular.file.dto.FileUploadPartsResp;
import io.github.jiangbyte.light.system.modular.file.service.FileUploadService;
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
public class FileUploadController {

    private final FileUploadService fileUploadService;

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = "system")
    @PostMapping("/init")
    public ApiResponse<FileUploadInitResp> init(@RequestBody FileUploadInitReq req) {
        return ApiResponse.ok(fileUploadService.init(req));
    }

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = "system")
    @PostMapping("/abort")
    public ApiResponse<Void> abort(@RequestBody FileUploadAbortReq req) {
        fileUploadService.abort(req);
        return ApiResponse.ok();
    }

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = "system")
    @PostMapping("/complete")
    public ApiResponse<FileUploadCompleteResp> complete(@RequestBody FileUploadCompleteReq req) {
        return ApiResponse.ok(fileUploadService.complete(req));
    }

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = "system")
    @PutMapping("/part")
    public ApiResponse<FilePutPartResp> putPart(
            @RequestParam(name = "object_key") String objectKey,
            @RequestParam(name = "upload_id") String uploadId,
            @RequestParam(name = "part_number") String partNumber,
            @RequestBody byte[] body) {
        return ApiResponse.ok(fileUploadService.putPart(objectKey, uploadId, partNumber, body));
    }

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = "system")
    @PostMapping("/part/url")
    public ApiResponse<FileUploadPartUrlResp> partUrl(@RequestBody FileUploadPartUrlReq req) {
        return ApiResponse.ok(fileUploadService.partUrl(req));
    }

    @SaCheckPermission(value = Perm.SYSTEM_FILE_UPLOAD, type = "system")
    @GetMapping("/parts")
    public ApiResponse<FileUploadPartsResp> parts(
            @RequestParam(name = "object_key") String objectKey,
            @RequestParam(name = "upload_id") String uploadId) {
        return ApiResponse.ok(fileUploadService.listParts(objectKey, uploadId));
    }
}
